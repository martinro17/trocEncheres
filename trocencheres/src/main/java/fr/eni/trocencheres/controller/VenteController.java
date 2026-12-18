package fr.eni.trocencheres.controller;

import java.io.IOException;
import java.security.Principal;
import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import fr.eni.trocencheres.bll.AdresseService;
import fr.eni.trocencheres.bll.ArticleAVendreService;
import fr.eni.trocencheres.bll.CategorieService;
import fr.eni.trocencheres.bll.UtilisateurService;
import fr.eni.trocencheres.bo.ArticleAVendre;
import fr.eni.trocencheres.bo.Utilisateur;

@Controller
public class VenteController {

    private final ArticleAVendreService articleAVendreService;
    private final CategorieService categorieService;
    private final AdresseService adresseService;
    private final UtilisateurService utilisateurService;

    public VenteController(ArticleAVendreService articleAVendreService, CategorieService categorieService,
            AdresseService adresseService, UtilisateurService utilisateurService) {
        this.articleAVendreService = articleAVendreService;
        this.categorieService = categorieService;
        this.adresseService = adresseService;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping("/vendre")
    public String afficherNouvelleVente(Model model) {
        model.addAttribute("article", new ArticleAVendre());
        model.addAttribute("categories", categorieService.listerCategories());
        model.addAttribute("adresses", adresseService.listerAdresses());
        return "nouvelle-vente";
    }

    @PostMapping(value = "/vendre", params = "action=annuler")
    public String annuler() {
        return "redirect:/";
    }

    @PostMapping(value = "/vendre", params = "action=suivant")
    public String vendre(
            @ModelAttribute("article") ArticleAVendre article,
            Principal principal) {
        Utilisateur vendeur = utilisateurService.findByEmail(principal.getName());
        article.setVendeur(vendeur);
        articleAVendreService.mettreEnVente(article);
        return "redirect:/vendre/" + article.getId() + "/photo";
    }

    @GetMapping("/vendre/{id}/photo")
    public String afficherPagePhoto(@PathVariable("id") Long id, Model model) {
        ArticleAVendre article = articleAVendreService.consulterVente(id); // findById()
        model.addAttribute("article", article);
        return "ajouter-photo";
    }

    @PostMapping("/vendre/{id}/photo")
    public String enregistrerPhoto(
            @PathVariable("id") long id,
            @RequestParam("action") String action,
            @RequestParam(value = "photo", required = false) MultipartFile photo,
            Authentication authentication) throws IOException {
        ArticleAVendre article = articleAVendreService.consulterVente(id);
        if (article == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName());
        if (utilisateur == null ||
                !article.getVendeur().getPseudo().equals(utilisateur.getPseudo())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if ("sansPhoto".equals(action)) {
            return "redirect:/";
        }
        if ("enregistrer".equals(action)) {
            articleAVendreService.ajouterPhoto(id, photo);
            return "redirect:/";
        }
        return "redirect:/";
    }

    @PostMapping("/vendre/{id}/annuler-vente")
    public String annulerVente(
            @PathVariable("id") Long id,
            Principal principal) {
        ArticleAVendre article = articleAVendreService.consulterVente(id);
        if (article == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        if (article.getDateDebutEncheres() == null || !article.getDateDebutEncheres().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        Utilisateur vendeur = utilisateurService.findByEmail(principal.getName());
        if (vendeur == null || !article.getVendeur().getPseudo().equals(vendeur.getPseudo())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        articleAVendreService.annulerVente(id);
        return "redirect:/";
    }

    @GetMapping("/vendre/{id}/modifier-vente")
    public String afficherModificationVente(
            @PathVariable("id") Long id,
            Model model,
            Principal principal) {
        ArticleAVendre article = articleAVendreService.consulterVente(id);
        if (article == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        Utilisateur vendeur = utilisateurService.findByEmail(principal.getName());
        if (vendeur == null ||
                article.getVendeur() == null ||
                !article.getVendeur().getPseudo().equals(vendeur.getPseudo())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        model.addAttribute("article", article);
        return "modifier-vente";
    }

    @PostMapping("/vendre/{id}/modifier-vente")
    public String modifierVente(
            @PathVariable("id") Long id,
            @ModelAttribute("article") ArticleAVendre articleForm,
            Principal principal) {
        ArticleAVendre article = articleAVendreService.consulterVente(id);
        if (article == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        Utilisateur vendeur = utilisateurService.findByEmail(principal.getName());
        if (vendeur == null ||
                article.getVendeur() == null ||
                !article.getVendeur().getPseudo().equals(vendeur.getPseudo())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        articleAVendreService.modifierVente(article, articleForm);
        return "redirect:/encheres/" + article.getId();
    }
}
