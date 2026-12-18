package fr.eni.trocencheres.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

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
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "nomArticle", required = false) String nomArticle,
            @RequestParam(name = "idCategorie", required = false) Long idCategorie,
            @RequestParam(name = "typeListe", required = false) String typeListe,
            @RequestParam(name = "filtreAchats", required = false, defaultValue = "ouvertes") String filtreAchats,
            @RequestParam(name = "filtreVentes", required = false, defaultValue = "enCours") String filtreVentes,
            Principal principal,
            Model model) {

        List<ArticleAVendre> articles = articleAVendreService.listerEncheresActives();

        long categorie = idCategorie == null ? 0L : idCategorie;

        // Nettoyage de la recherche
        nomArticle = (nomArticle == null || nomArticle.isBlank())
                ? null
                : nomArticle.trim();

        boolean rechercheActive = nomArticle != null || categorie != 0;

        if (typeListe == null || typeListe.isBlank()) {
            articles = rechercheActive
                    ? articleAVendreService.filtrer(nomArticle, categorie)
                    : articleAVendreService.listerEncheresActives();
        } else {
            if (principal == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
            }
            Utilisateur utilisateur = utilisateurService.findByEmail(principal.getName());
            if (utilisateur == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
            }
            String pseudo = utilisateur.getPseudo();
            switch (typeListe) {
                case "achats":
                    switch (filtreAchats) {
                        case "ouvertes":
                            articles = rechercheActive
                                    ? articleAVendreService.filtrer(nomArticle, categorie)
                                    : articleAVendreService.listerEncheresActives();
                            break;
                        case "enCours":
                            articles = articleAVendreService.filtrerMesEncheresEnCours(pseudo, nomArticle, categorie);
                            break;
                        case "remportees":
                            articles = articleAVendreService.filtrerMesEncheresRemportees(pseudo, nomArticle,
                                    categorie);
                            break;
                        default:
                            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Filtre d'achat invalide");
                    }
                    break;
                case "ventes":
                    int statut;
                    switch (filtreVentes) {
                        case "nonDebutees":
                            statut = ArticleAVendreService.STATUT_NON_COMMENCEE;
                            break;
                        case "terminees":
                            statut = ArticleAVendreService.STATUT_CLOTUREE;
                            break;
                        case "livrees":
                            statut = ArticleAVendreService.STATUT_LIVREE;
                            break;
                        case "enCours":
                            statut = ArticleAVendreService.STATUT_EN_COURS;
                            break;
                        default:
                            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Filtre de vente invalide");
                    }
                    articles = articleAVendreService.filtrerMesVentes(pseudo, nomArticle, categorie, statut);
                    break;
                default:
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type de liste invalide");
            }
        }

        int taillePage = 6;
        int totalArticles = articles.size();
        int totalPages = (int) Math.ceil((double) totalArticles / taillePage);
        if (page < 0) {
            page = 0;
        }
        if (totalPages > 0 && page >= totalPages) {
            page = totalPages - 1;
        }
        int debut = page * taillePage;
        int fin = Math.min(debut + taillePage, totalArticles);
        articles = articles.subList(debut, fin);

        model.addAttribute("pageActuelle", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalArticles", totalArticles);
        model.addAttribute("taillePage", taillePage);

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
