package fr.eni.trocencheres.bll;

import java.time.LocalDate;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

    public static final int AUGMENTATION_MINIMUM = 1;

    private final EnchereDAO enchereDAO;
    private final ArticleAVendreDAO articleDAO;
    private final UtilisateurDAO utilisateurDAO;

    public EnchereService(EnchereDAO enchereDAO, ArticleAVendreDAO articleDAO, UtilisateurDAO utilisateurDAO) {
        this.enchereDAO = enchereDAO;
        this.articleDAO = articleDAO;
        this.utilisateurDAO = utilisateurDAO;
    }

    
     //Faire une enchère, si une étape échoue, aucun point n'est débité et rien n'est enregistré.
     
    @Transactional
    public Enchere encherir(long articleId, String pseudoEncherisseur, int montant) {
        ArticleAVendre article = articleDAO.findById(articleId);
        if (article == null) {
            throw new BusinessException("Article introuvable.");
        }
        if (article.getStatut() != ArticleAVendreService.STATUT_EN_COURS) {
            throw new BusinessException("Les enchères ne sont pas ouvertes sur cet article.");
        }
        // Les enchères restent ouvertes toute la journée de la date de fin, et s'arrêtent à minuit.
        LocalDate fin = article.getDateFinEncheres();
        if (fin != null && fin.isBefore(LocalDate.now())) {
            throw new BusinessException("Les enchères sont terminées sur cet article.");
        }

        Utilisateur encherisseur = utilisateurDAO.findById(pseudoEncherisseur);
        if (encherisseur == null) {
            throw new BusinessException("Utilisateur introuvable.");
        }

        // Tarif actuel = meilleure offre, ou prix de départ s'il n'y a pas encore d'offre.
        int tarifActuel = Math.max(article.getPrixVente(), article.getPrixInitial());
        if (montant < tarifActuel + AUGMENTATION_MINIMUM) {
            throw new BusinessException(
                    "Votre offre doit être d'au moins " + (tarifActuel + AUGMENTATION_MINIMUM) + " points.");
        }

        // Le crédit ne peut jamais devenir négatif.
        int creditDisponible = encherisseur.getCredit();
        Optional<Enchere> meilleure = meilleureOffre(articleId);
        if (meilleure.isPresent()
                && meilleure.get().getAcquereur().getPseudo().equals(pseudoEncherisseur)) {
            creditDisponible += meilleure.get().getMontant();
        }
        if (montant > creditDisponible) {
            throw new BusinessException("Crédit insuffisant pour cette enchère.");
        }
        
     // L'ancien meilleur enchérisseur est recrédité (même si c'est la même personne)
        meilleureOffre(articleId).ifPresent(ancienne -> {
            if (ancienne.getAcquereur().getPseudo().equals(pseudoEncherisseur)) {
                encherisseur.setCredit(encherisseur.getCredit() + ancienne.getMontant());
            } else {
                Utilisateur ancien = ancienne.getAcquereur();
                utilisateurDAO.updateCredit(ancien.getPseudo(), ancien.getCredit() + ancienne.getMontant());
            }
        });

        // On débite les points de l'enchérisseur
        encherisseur.setCredit(encherisseur.getCredit() - montant);
        utilisateurDAO.updateCredit(pseudoEncherisseur, encherisseur.getCredit());

        // On enregistre l'enchère
        Enchere enchere = new Enchere(LocalDateTime.now(), montant, encherisseur, article);
        enchereDAO.save(enchere);

        // On met à jour la meilleure offre
        article.setPrixVente(montant);
        articleDAO.update(article);

        return enchere;
    }

    //La meilleure offre d'un article, s'il y en a une. 
    public Optional<Enchere> meilleureOffre(long articleId) {
        return enchereDAO.findByArticleAVendreId(articleId).stream()
                .max(Comparator.comparingInt(Enchere::getMontant));
    }

    //Les enchères d'un article, de la plus haute à la plus basse.
    public List<Enchere> listerEncheres(long articleId) {
        return enchereDAO.findByArticleAVendreId(articleId).stream()
                .sorted(Comparator.comparingInt(Enchere::getMontant).reversed())
                .toList();
    }
    
  //Les enchérisseurs d'un article : une ligne par personne (sa dernière enchère),
  //triés du montant le plus haut au plus bas.
  public List<Enchere> listerEncherisseurs(long articleId) {
      Map<String, Enchere> derniereParPseudo = new HashMap<>();
      for (Enchere e : enchereDAO.findByArticleAVendreId(articleId)) {
          String pseudo = e.getAcquereur().getPseudo();
          Enchere existante = derniereParPseudo.get(pseudo);
          if (existante == null || e.getDate().isAfter(existante.getDate())) {
              derniereParPseudo.put(pseudo, e);
          }
      }
      return derniereParPseudo.values().stream()
              .sorted(Comparator.comparingInt(Enchere::getMontant).reversed())
              .toList();
  }
}