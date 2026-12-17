
package fr.eni.trocencheres.bll;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.eni.trocencheres.bo.Adresse;
import fr.eni.trocencheres.bo.ArticleAVendre;
import fr.eni.trocencheres.bo.Enchere;
import fr.eni.trocencheres.bo.Utilisateur;
import fr.eni.trocencheres.dal.AnonymisationDAO;
import fr.eni.trocencheres.dal.ArticleAVendreDAO;
import fr.eni.trocencheres.dal.EnchereDAO;
import fr.eni.trocencheres.dal.UtilisateurDAO;

@Service
public class AnonymisationService {

    private static final Logger log =
            LoggerFactory.getLogger(AnonymisationService.class);

    private static final int STATUT_NON_COMMENCEE = 0;
    private static final int STATUT_EN_COURS = 1;
    private static final int STATUT_ANNULEE = 100;

    private final UtilisateurDAO utilisateurDAO;
    private final ArticleAVendreDAO articleDAO;
    private final EnchereDAO enchereDAO;
    private final AnonymisationDAO anonymisationDAO;
    private final ArticleAVendreService articleAVendreService;

    private final PasswordEncoder passwordEncoder =
            PasswordEncoderFactories.createDelegatingPasswordEncoder();

    public AnonymisationService(
            UtilisateurDAO utilisateurDAO,
            ArticleAVendreDAO articleDAO,
            EnchereDAO enchereDAO,
            AnonymisationDAO anonymisationDAO,
            ArticleAVendreService articleAVendreService) {

        this.utilisateurDAO = utilisateurDAO;
        this.articleDAO = articleDAO;
        this.enchereDAO = enchereDAO;
        this.anonymisationDAO = anonymisationDAO;
        this.articleAVendreService = articleAVendreService;
    }

    @Transactional
    public void anonymiserCompte(String pseudo) {

        log.info("Anonymisation du compte {} demandée", pseudo);

        // 1. Récupération du compte
        Utilisateur utilisateur = utilisateurDAO.findById(pseudo);

        if (utilisateur == null) {
            throw new BusinessException("Utilisateur introuvable.");
        }

        // 2. Vérification des transactions en cours
        verifierAbsenceTransactionsEnCours(pseudo);

        // 3. Création d'une adresse neutre
        Adresse adresseNeutre = anonymisationDAO.creerAdresseNeutre();

        log.debug(
                "Adresse neutre créée pour l'anonymisation du compte {}",
                pseudo
        );

        // 4. Neutralisation des informations personnelles
        utilisateur.setNom("Anonymise");
        utilisateur.setPrenom("Anonymise");
        utilisateur.setEmail(
                "anonyme-" + UUID.randomUUID() + "@example.invalid"
        );
        utilisateur.setTelephone(null);

        // Génération d'un mot de passe aléatoire et encodé
        utilisateur.setMotDePasse(
                passwordEncoder.encode(UUID.randomUUID().toString())
        );

        utilisateur.setAdresse(adresseNeutre);
        utilisateur.setCredit(0);
        utilisateur.setAdmin(false);

        // 5. Enregistrement du compte modifié
        utilisateurDAO.update(utilisateur);

        log.info("Compte {} anonymisé", pseudo);
    }

    private void annulerVente(ArticleAVendre article) {

        article.setStatut(STATUT_ANNULEE);
        articleDAO.update(article);

        log.info(
                "Vente {} annulée (anonymisation du vendeur)",
                article.getId()
        );
    }

    private void rembourserMeilleurEncherisseur(ArticleAVendre article) {

        List<Enchere> encheres =
                enchereDAO.findByArticleAVendreId(article.getId());

        if (encheres.isEmpty()) {
            log.debug(
                    "Aucune enchère à rembourser sur l'article {}",
                    article.getId()
            );
            return;
        }

        // Recherche de l'enchère la plus élevée
        Enchere meilleureEnchere = encheres.stream()
                .max(Comparator.comparingInt(Enchere::getMontant))
                .orElseThrow();

        String pseudoEncherisseur =
                meilleureEnchere.getAcquereur().getPseudo();

        // Récupération du crédit réel en base
        Utilisateur encherisseur =
                utilisateurDAO.findById(pseudoEncherisseur);

        int nouveauCredit = Math.addExact(
                encherisseur.getCredit(),
                meilleureEnchere.getMontant()
        );

        // Remboursement de l'enchérisseur
        utilisateurDAO.updateCredit(
                pseudoEncherisseur,
                nouveauCredit
        );

        log.info(
                "{} points remboursés à {} (article {}, vente annulée)",
                meilleureEnchere.getMontant(),
                pseudoEncherisseur,
                article.getId()
        );
    }

    @Transactional
    public void annulerVentesEtRembourser(String pseudo) {

        List<ArticleAVendre> articles =
                articleDAO.findByVendeurPseudo(pseudo);

        log.debug(
                "{} vente(s) trouvée(s) pour le vendeur {}",
                articles.size(),
                pseudo
        );

        for (ArticleAVendre article : articles) {

            int statut = article.getStatut();

            if (statut == STATUT_NON_COMMENCEE) {
                annulerVente(article);

            } else if (statut == STATUT_EN_COURS) {
                rembourserMeilleurEncherisseur(article);
                annulerVente(article);
            }
        }
    }

    public void verifierAbsenceTransactionsEnCours(String pseudo) {

        // 1. Vérifier les ventes dont l'utilisateur est le vendeur
        List<ArticleAVendre> ventes =
                articleDAO.findByVendeurPseudo(pseudo);

        for (ArticleAVendre article : ventes) {

            int statut = article.getStatut();

            if (statut == STATUT_NON_COMMENCEE
                    || statut == STATUT_EN_COURS) {

                throw new BusinessException(
                        "Vous ne pouvez pas supprimer votre compte tant que vous avez des ventes en cours."
                );
            }

            if (statut == ArticleAVendreService.STATUT_CLOTUREE
                    && articleAVendreService.gagnant(article.getId()).isPresent()) {

                throw new BusinessException(
                        "Vous ne pouvez pas supprimer votre compte tant qu'un article vendu n'a pas été retiré."
                );
            }
        }

        // 2. Vérifier les enchères déposées par l'utilisateur
        List<Enchere> encheres =
                enchereDAO.findByAcquereurPseudo(pseudo);

        for (Enchere enchere : encheres) {

            ArticleAVendre article = enchere.getArticleAVendre();

            // Vente clôturée : vérifier si l'utilisateur a remporté l'article
            if (article.getStatut()
                    == ArticleAVendreService.STATUT_CLOTUREE) {

                boolean utilisateurGagnant =
                        articleAVendreService.gagnant(article.getId())
                                .map(gagnant ->
                                        gagnant.getPseudo().equals(pseudo))
                                .orElse(false);

                if (utilisateurGagnant) {
                    throw new BusinessException(
                            "Vous ne pouvez pas supprimer votre compte tant que vous devez retirer un article remporté."
                    );
                }
            }

            // Vente en cours : vérifier si l'utilisateur est le meilleur enchérisseur
            if (article.getStatut()
                    == ArticleAVendreService.STATUT_EN_COURS) {

                List<Enchere> encheresArticle =
                        enchereDAO.findByArticleAVendreId(article.getId());

                boolean meilleurEncherisseur =
                        encheresArticle.stream()
                                .max((e1, e2) -> Integer.compare(
                                        e1.getMontant(),
                                        e2.getMontant()
                                ))
                                .map(meilleureEnchere ->
                                        meilleureEnchere.getAcquereur()
                                                .getPseudo().equals(pseudo))
                                .orElse(false);

                if (meilleurEncherisseur) {
                    throw new BusinessException(
                            "Vous ne pouvez pas supprimer votre compte tant que vous êtes le meilleur enchérisseur d'une vente en cours."
                    );
                }
            }
        }
    }
}
