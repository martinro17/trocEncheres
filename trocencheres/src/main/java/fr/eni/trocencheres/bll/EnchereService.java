package fr.eni.trocencheres.bll;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.eni.trocencheres.bo.ArticleAVendre;
import fr.eni.trocencheres.bo.Enchere;
import fr.eni.trocencheres.bo.Utilisateur;
import fr.eni.trocencheres.dal.ArticleAVendreDAO;
import fr.eni.trocencheres.dal.EnchereDAO;
import fr.eni.trocencheres.dal.UtilisateurDAO;

@Service
public class EnchereService {

	private static final Logger log = LoggerFactory.getLogger(EnchereService.class);

	public static final int AUGMENTATION_MINIMUM = 1;

	private final EnchereDAO enchereDAO;
	private final ArticleAVendreDAO articleDAO;
	private final UtilisateurDAO utilisateurDAO;

	public EnchereService(EnchereDAO enchereDAO, ArticleAVendreDAO articleDAO, UtilisateurDAO utilisateurDAO) {
		this.enchereDAO = enchereDAO;
		this.articleDAO = articleDAO;
		this.utilisateurDAO = utilisateurDAO;
	}

	// Faire une enchère, si une étape échoue, aucun point n'est débité et rien
	// n'est enregistré.

	@Transactional
	public Enchere encherir(long articleId, String pseudoEncherisseur, int montant) {
		ArticleAVendre article = articleDAO.findById(articleId);
		if (article == null) {
			log.warn("Enchère refusée : article {} introuvable", articleId);
			throw new BusinessException("Article introuvable.");
		}
		if (article.getStatut() != ArticleAVendreService.STATUT_EN_COURS) {
			log.warn("Enchère refusée : enchères non ouvertes sur l'article {}", articleId);
			throw new BusinessException("Les enchères ne sont pas ouvertes sur cet article.");
		}
		// Les enchères restent ouvertes toute la journée de la date de fin, et
		// s'arrêtent à minuit.
		LocalDate fin = article.getDateFinEncheres();
		if (fin != null && fin.isBefore(LocalDate.now())) {
			log.warn("Enchère refusée : enchères terminées sur l'article {}", articleId);
			throw new BusinessException("Les enchères sont terminées sur cet article.");
		}
		Utilisateur encherisseur = utilisateurDAO.findById(pseudoEncherisseur);
		if (encherisseur == null) {
			log.warn("Enchère refusée : utilisateur {} introuvable", pseudoEncherisseur);
			throw new BusinessException("Utilisateur introuvable.");
		}
		// Tarif actuel = meilleure offre, ou prix de départ s'il n'y a pas encore
		// d'offre.
		int tarifActuel = Math.max(article.getPrixVente(), article.getPrixInitial());
		if (montant < tarifActuel + AUGMENTATION_MINIMUM) {
			log.warn("Enchère refusée : {} points est trop bas pour l'article {} (tarif actuel : {})", montant,
					articleId, tarifActuel);
			throw new BusinessException(
					"Votre offre doit être d'au moins " + (tarifActuel + AUGMENTATION_MINIMUM) + " points.");
		}
		// Le crédit ne peut jamais devenir négatif.
		int creditDisponible = encherisseur.getCredit();
		Optional<Enchere> meilleure = meilleureOffre(articleId);
		if (meilleure.isPresent() && meilleure.get().getAcquereur().getPseudo().equals(pseudoEncherisseur)) {
			creditDisponible += meilleure.get().getMontant();
		}
		if (montant > creditDisponible) {
			log.warn(
					"Enchère refusée : crédit insuffisant pour {} sur l'article {} (montant : {}, crédit disponible : {})",
					pseudoEncherisseur, articleId, montant, creditDisponible);
			throw new BusinessException("Crédit insuffisant pour cette enchère.");
		}
		// Remboursement de l'ancien meilleur enchérisseur
		meilleure.ifPresent(ancienne -> {
			Utilisateur ancien = ancienne.getAcquereur();
			utilisateurDAO.updateCredit(ancien.getPseudo(), ancien.getCredit() + ancienne.getMontant());
			log.info("{} points remboursés à {} (article {})", ancienne.getMontant(), ancien.getPseudo(), articleId);
		});
		// Débit du nouvel enchérisseur
		int nouveauCredit = creditDisponible - montant;
		utilisateurDAO.updateCredit(pseudoEncherisseur, nouveauCredit);
		log.info("{} points débités à {} (article {})", montant, pseudoEncherisseur, articleId);
		// On enregistre l'enchère
		Enchere enchere = new Enchere(LocalDateTime.now(), montant, encherisseur, article);
		enchereDAO.save(enchere);
		// On met à jour la meilleure offre
		article.setPrixVente(montant);
		articleDAO.update(article);
		log.info("Enchère enregistrée : {} points par {} sur l'article {}", montant, pseudoEncherisseur, articleId);
		return enchere;
	}

	// La meilleure offre d'un article, s'il y en a une.
	public Optional<Enchere> meilleureOffre(long articleId) {
		return enchereDAO.findByArticleAVendreId(articleId).stream().max(Comparator.comparingInt(Enchere::getMontant));
	}

	// Les enchères d'un article, de la plus haute à la plus basse.
	public List<Enchere> listerEncheres(long articleId) {
		return enchereDAO.findByArticleAVendreId(articleId).stream()
				.sorted(Comparator.comparingInt(Enchere::getMontant).reversed()).toList();
	}

	// Les enchérisseurs d'un article : une ligne par personne (sa dernière
	// enchère),
	// triés du montant le plus haut au plus bas.
	public List<Enchere> listerEncherisseurs(long articleId) {
		Map<String, Enchere> derniereParPseudo = new HashMap<>();
		for (Enchere e : enchereDAO.findByArticleAVendreId(articleId)) {
			String pseudo = e.getAcquereur().getPseudo();
			Enchere existante = derniereParPseudo.get(pseudo);
			if (existante == null || e.getDate().isAfter(existante.getDate())) {
				derniereParPseudo.put(pseudo, e);
			}
		}
		return derniereParPseudo.values().stream().sorted(Comparator.comparingInt(Enchere::getMontant).reversed())
				.toList();
	}
}
