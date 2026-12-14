package fr.eni.trocencheres.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import fr.eni.trocencheres.bll.ArticleAVendreService;
import fr.eni.trocencheres.bll.CategorieService;
import fr.eni.trocencheres.bll.UtilisateurService;
import fr.eni.trocencheres.bo.ArticleAVendre;
import fr.eni.trocencheres.bo.Utilisateur;

@Controller
public class AccueilController {

    private final ArticleAVendreService articleAVendreService;
    private final UtilisateurService utilisateurService;
    private final CategorieService categorieService;

    public AccueilController(
            ArticleAVendreService articleAVendreService,
            UtilisateurService utilisateurService,
            CategorieService categorieService) {
        this.articleAVendreService = articleAVendreService;
        this.utilisateurService = utilisateurService;
        this.categorieService = categorieService;
    }

    @GetMapping("/")
    public String afficherAccueil(
            @RequestParam(name = "nomArticle", required = false) String nomArticle,
            @RequestParam(name = "idCategorie", required = false) Long idCategorie,
            @RequestParam(name = "typeListe", required = false) String typeListe,
            @RequestParam(name = "filtreAchats", required = false, defaultValue = "ouvertes") String filtreAchats,
            @RequestParam(name = "filtreVentes", required = false, defaultValue = "enCours") String filtreVentes,
            Principal principal,
            Model model) {

        List<ArticleAVendre> articles;

        long categorie = idCategorie == null ? 0L : idCategorie;

        // Par défaut : enchères ouvertes
        articles = articleAVendreService.listerEncheresActives();

        // Traitement des filtres personnels uniquement si l'utilisateur est connecté
        if (principal != null && typeListe != null) {

            Utilisateur utilisateur =
                    utilisateurService.findByEmail(principal.getName());

            String pseudo = utilisateur.getPseudo();

            if ("achats".equals(typeListe)) {

                switch (filtreAchats) {

                    case "ouvertes":
                        if ((nomArticle == null || nomArticle.isBlank()) && categorie == 0) {
                            articles = articleAVendreService.listerEncheresActives();
                        } else {
                            articles = articleAVendreService.filtrer(nomArticle, categorie);
                        }
                        break;

                    case "enCours":
                        articles = articleAVendreService.listerMesEncheresEnCours(pseudo);
                        break;

                    case "remportees":
                        articles = articleAVendreService.listerMesEncheresRemportees(pseudo);
                        break;
                }

            } else if ("ventes".equals(typeListe)) {

                int statut;

                switch (filtreVentes) {

                    case "nonDebutees":
                        statut = ArticleAVendreService.STATUT_NON_COMMENCEE;
                        break;

                    case "terminees":
                        statut = ArticleAVendreService.STATUT_CLOTUREE;
                        break;

                    case "enCours":
                    default:
                        statut = ArticleAVendreService.STATUT_EN_COURS;
                        break;
                }

                articles = articleAVendreService.filtrerMesVentes(
                        pseudo, nomArticle, categorie, statut);
            }

        } else if ((nomArticle != null && !nomArticle.isBlank()) || categorie != 0) {

            // Recherche générale pour les visiteurs et les utilisateurs connectés
            articles = articleAVendreService.filtrer(nomArticle, categorie);
        }

        model.addAttribute("articles", articles);
        model.addAttribute("nomArticle", nomArticle);
        model.addAttribute("idCategorie", idCategorie);

        // Pour conserver les choix dans les menus
        model.addAttribute("typeListe", typeListe);
        model.addAttribute("filtreAchats", filtreAchats);
        model.addAttribute("filtreVentes", filtreVentes);
        model.addAttribute("categories", categorieService.listerCategories());

        return "accueil";
    }
}
