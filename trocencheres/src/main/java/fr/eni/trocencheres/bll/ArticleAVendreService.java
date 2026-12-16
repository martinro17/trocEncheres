package fr.eni.trocencheres.bll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import fr.eni.trocencheres.bo.ArticleAVendre;
import fr.eni.trocencheres.bo.Enchere;
import fr.eni.trocencheres.bo.Utilisateur;
import fr.eni.trocencheres.dal.AdresseDAO;
import fr.eni.trocencheres.dal.ArticleAVendreDAO;
import fr.eni.trocencheres.dal.EnchereDAO;
import fr.eni.trocencheres.dal.UtilisateurDAO;

//Cycle de vie d'une vente (voir le schéma) :
//Créée (0) -> En cours (1) -> Enchères terminées (2) -> Retrait effectué (3)
//Une vente peut être annulée (100) tant qu'elle est "Créée".

@Service
public class ArticleAVendreService {

    // Codes des statuts d'une enchère .
    public static final int STATUT_NON_COMMENCEE = 0;
    public static final int STATUT_EN_COURS = 1;
    public static final int STATUT_CLOTUREE = 2;
    public static final int STATUT_LIVREE = 3;
    public static final int STATUT_ANNULEE = 100;

    private final ArticleAVendreDAO articleDAO;
    private final EnchereDAO enchereDAO;
    private final UtilisateurDAO utilisateurDAO;
    private final AdresseDAO adresseDAO;

    public ArticleAVendreService(ArticleAVendreDAO articleDAO, EnchereDAO enchereDAO, UtilisateurDAO utilisateurDAO,
            AdresseDAO adresseDAO) {
        this.articleDAO = articleDAO;
        this.enchereDAO = enchereDAO;
        this.utilisateurDAO = utilisateurDAO;
        this.adresseDAO = adresseDAO;
    }

    // Mise en vente, modification, annulation

    // Mettre un article en vente, au prix de départ.
    @Transactional
    public void mettreEnVente(ArticleAVendre article) {
        verifierArticle(article);
        article.setStatut(statutInitial(article));
        article.setPrixVente(article.getPrixInitial());
        // Sans lieu de retrait précisé, on prend l'adresse du vendeur.
        if (article.getRetrait() == null) {
            if (article.getVendeur() == null
                    || article.getVendeur().getAdresse() == null) {
                throw new BusinessException("Aucune adresse de retrait disponible.");
            }
            article.setRetrait(article.getVendeur().getAdresse());
        }
        if (article.getRetrait().getId() == 0) {
            adresseDAO.save(article.getRetrait());
        }
        articleDAO.save(article);
    }

    // Modifier une vente : possible seulement tant que les enchères n'ont pas
    // commencé.
    public void modifierVente(ArticleAVendre existant, ArticleAVendre articleForm) {
        verifierEncheresPasCommencees(existant);
        verifierArticle(existant);
        existant.setPrixInitial(articleForm.getPrixInitial());
        existant.setDateDebutEncheres(articleForm.getDateDebutEncheres());
        existant.setDateFinEncheres(articleForm.getDateFinEncheres());
        existant.setStatut(statutInitial(existant));
        existant.setPrixVente(existant.getPrixInitial());
        articleDAO.update(existant);
    }

    // Annuler une vente : possible seulement tant que les enchères n'ont pas
    // commencé.
    public void annulerVente(long id) {
        ArticleAVendre existant = consulterVente(id);
        verifierEncheresPasCommencees(existant);

        existant.setStatut(STATUT_ANNULEE);
        articleDAO.update(existant);
    }

    // Consultation

    // Détail d'une vente.
    public ArticleAVendre consulterVente(long id) {
        ArticleAVendre article = articleDAO.findById(id);
        if (article == null) {
            throw new BusinessException("Article introuvable.");
        }
        return article;
    }

    // Les enchères actives (statut "en cours").
    public List<ArticleAVendre> listerEncheresActives() {
        return articleDAO.findAll().stream().filter(a -> a.getStatut() == STATUT_EN_COURS).toList();
    }

    // Filtrer les enchères actives par nom et par catégorie.
    public List<ArticleAVendre> filtrer(String nom, long categorieId) {
        List<ArticleAVendre> base = categorieId > 0
                ? articleDAO.findByCategorieId(categorieId)
                : articleDAO.findAll();
        String recherche = normaliserTexte(nom);
        return base.stream()
                .filter(a -> a.getStatut() == STATUT_EN_COURS)
                .filter(a -> normaliserTexte(a.getNom()).contains(recherche))
                .toList();
    }

    // Le gagnant d'une vente : la meilleure offre, une fois les enchères terminées.
    // Vide s'il n'y a pas eu d'offre (l'objet n'est alors pas vendu).
    public Optional<Utilisateur> gagnant(long articleId) {
        ArticleAVendre article = consulterVente(articleId);
        if (article == null) {
            throw new BusinessException("Article introuvable.");
        }
        if (article.getStatut() != STATUT_CLOTUREE
                && article.getStatut() != STATUT_LIVREE) {
            return Optional.empty();
        }
        return meilleureOffre(articleId).map(Enchere::getAcquereur);
    }

    // Changements d'état automatiques (PlanificationVentes)

    // Les ventes dont la date de début est arrivée. Retourne le nombre de ventes
    // activées.

    @Transactional
    public int activerVentes() {
        LocalDate aujourdhui = LocalDate.now(ZoneId.of("Europe/Paris"));
        int nombre = 0;
        for (ArticleAVendre article : articleDAO.findAll()) {
            LocalDate debut = article.getDateDebutEncheres();
            if (article.getStatut() == STATUT_NON_COMMENCEE && debut != null && !debut.isAfter(aujourdhui)) {
                article.setStatut(STATUT_EN_COURS);
                articleDAO.update(article);
                nombre++;
            }
        }
        return nombre;
    }

    // Enchères terminées : les ventes dont la date de fin est passée.
    // La vente reste ouverte toute la journée ; elle se clôture à minuit.
    // Sans aucune offre, la vente est simplement clôturée (l'objet n'est pas
    // vendu).
    // Retourne le nombre de ventes clôturées.

    @Transactional
    public int cloturerVentes() {
        LocalDate aujourdhui = LocalDate.now(ZoneId.of("Europe/Paris"));
        int nombre = 0;
        for (ArticleAVendre article : articleDAO.findAll()) {
            LocalDate fin = article.getDateFinEncheres();
            if (article.getStatut() == STATUT_EN_COURS && fin != null && !fin.isAfter(aujourdhui)) {
                article.setStatut(STATUT_CLOTUREE);
                articleDAO.update(article);
                nombre++;
            }
        }
        return nombre;
    }

    // Livraison (retrait de la marchandise)

    // Enchères terminées -> Retrait effectué.
    // Le vendeur confirme que l'article a été retiré ; il reçoit alors les points
    // de la vente.

    @Transactional
    public void livrer(long articleId, String pseudoVendeur) {
        ArticleAVendre article = consulterVente(articleId);
        if (article.getVendeur() == null || article.getVendeur().getPseudo() == null
                || !article.getVendeur().getPseudo().equals(pseudoVendeur)) {
            throw new BusinessException("Seul le vendeur peut confirmer la livraison.");
        }
        if (article.getStatut() != STATUT_CLOTUREE) {
            throw new BusinessException(
                    "La livraison n'est possible que pour une vente dont les enchères sont terminées.");
        }
        Optional<Enchere> meilleure = meilleureOffre(articleId);
        if (meilleure.isEmpty()) {
            throw new BusinessException("Cette vente n'a pas d'acquéreur : il n'y a rien à livrer.");
        }
        Utilisateur vendeur = utilisateurDAO.findById(pseudoVendeur);
        if (vendeur == null) {
            throw new BusinessException("Utilisateur introuvable.");
        }
        // Le vendeur reçoit les points après la livraison.
        int points = meilleure.get().getMontant();
        utilisateurDAO.updateCredit(pseudoVendeur, vendeur.getCredit() + points);
        article.setPrixVente(points);
        article.setStatut(STATUT_LIVREE);
        articleDAO.update(article);
    }

    // Contrôles

    // Si la vente commence aujourd'hui, elle est tout de suite "en cours"
    private int statutInitial(ArticleAVendre article) {
        return article.getDateDebutEncheres().isAfter(LocalDate.now()) ? STATUT_NON_COMMENCEE : STATUT_EN_COURS;
    }

    private Optional<Enchere> meilleureOffre(long articleId) {
        return enchereDAO.findByArticleAVendreId(articleId).stream().max(Comparator.comparingInt(Enchere::getMontant));
    }

    private void verifierEncheresPasCommencees(ArticleAVendre article) {
        if (article.getStatut() != STATUT_NON_COMMENCEE) {
            throw new BusinessException(
                    "Cette vente ne peut être modifiée ou annulée que tant que les enchères n'ont pas commencé.");
        }
    }

    private void verifierArticle(ArticleAVendre article) {
        if (article == null) {
            throw new BusinessException("Les informations de l'article sont obligatoires.");
        }
        if (article.getNom() == null || article.getNom().isBlank()) {
            throw new BusinessException("Le titre de l'article est obligatoire.");
        }
        if (article.getDescription() == null || article.getDescription().isBlank()) {
            throw new BusinessException("La description est obligatoire.");
        }
        if (article.getPrixInitial() < 0) {
            throw new BusinessException("Le prix de départ ne peut pas être négatif.");
        }
        if (article.getCategorie() == null) {
            throw new BusinessException("La catégorie est obligatoire.");
        }
        if (article.getVendeur() == null) {
            throw new BusinessException("Le vendeur est obligatoire.");
        }

        LocalDate debut = article.getDateDebutEncheres();
        LocalDate fin = article.getDateFinEncheres();
        if (debut == null || fin == null) {
            throw new BusinessException("Les dates de début et de fin sont obligatoires.");
        }
        if (debut.isBefore(LocalDate.now())) {
            throw new BusinessException("La date de début ne peut pas être dans le passé.");
        }
        if (!fin.isAfter(debut)) {
            throw new BusinessException("La date de fin doit être après la date de début.");
        }
    }

    public void ajouterPhoto(long id, MultipartFile photo) throws IOException {
        if (photo == null || photo.isEmpty()) {
            throw new IllegalArgumentException("Aucune photo sélectionnée");
        }
        // Validate image type
        String contentType = photo.getContentType();
        Map<String, String> extensions = Map.of(
                "image/jpeg", ".jpg",
                "image/png", ".png",
                "image/gif", ".gif",
                "image/webp", ".webp");
        String extension = extensions.get(contentType);
        if (extension == null) {
            throw new IllegalArgumentException("Format d'image invalide");
        }
        // Generate unique filename
        String fileName = UUID.randomUUID() + extension;
        // Create upload directory
        Path directory = Paths.get("uploads")
                .toAbsolutePath()
                .normalize();
        Files.createDirectories(directory);
        // Save image
        Path filePath = directory.resolve(fileName);
        Files.copy(photo.getInputStream(), filePath);
        // Update photo path in database
        articleDAO.updatePhoto(id, fileName);
    }

    // Récupérer les articles sur lesquels l'utilisateur a enchéri,
    // en supprimant les doublons.
    private List<ArticleAVendre> recupererArticlesEncheris(String pseudo) {
        return enchereDAO.findByAcquereurPseudo(pseudo).stream()
                .map(Enchere::getArticleAVendre)
                .collect(Collectors.toMap(
                        ArticleAVendre::getId,
                        Function.identity(),
                        (premier, doublon) -> premier,
                        LinkedHashMap::new))
                .values()
                .stream()
                .toList();
    }

    // Articles sur lesquels l'utilisateur a enchéri
    // et dont les enchères sont encore ouvertes.
    public List<ArticleAVendre> filtrerMesEncheresEnCours(
            String pseudo, String nomArticle, long categorie) {
        return recupererArticlesEncheris(pseudo).stream()
                .filter(a -> a.getStatut() == STATUT_EN_COURS)
                .filter(a -> nomArticle == null
                        || a.getNom().toLowerCase().contains(nomArticle.toLowerCase()))
                .filter(a -> categorie == 0
                        || a.getCategorie().getId() == categorie)
                .toList();
    }

    // Articles remportés par l'utilisateur.
    public List<ArticleAVendre> filtrerMesEncheresRemportees(
            String pseudo, String nomArticle, long categorie) {
        return recupererArticlesEncheris(pseudo).stream()
                .filter(a -> a.getStatut() == STATUT_CLOTUREE
                        || a.getStatut() == STATUT_LIVREE)
                .filter(a -> gagnant(a.getId())
                        .map(g -> g.getPseudo().equals(pseudo))
                        .orElse(false))
                .filter(a -> nomArticle == null
                        || a.getNom().toLowerCase().contains(nomArticle.toLowerCase()))
                .filter(a -> categorie == 0
                        || a.getCategorie().getId() == categorie)
                .toList();
    }

    public List<ArticleAVendre> filtrerMesVentes(
            String pseudo,
            String nom,
            long categorieId,
            int statut) {
        String recherche = normaliserTexte(nom);
        return articleDAO.findByVendeurPseudo(pseudo).stream()
                .filter(a -> a.getStatut() == statut)
                .filter(a -> normaliserTexte(a.getNom()).contains(recherche))
                .filter(a -> categorieId <= 0
                        || a.getCategorie().getId() == categorieId)
                .toList();
    }

    private String normaliserTexte(String texte) {
        if (texte == null) {
            return "";
        }
        return Normalizer.normalize(texte, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .trim();
    }
}
