package fr.eni.trocencheres.controller;

import java.io.IOException;
import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import fr.eni.trocencheres.bll.ArticleAVendreService;
import fr.eni.trocencheres.bo.ArticleAVendre;

@Controller
public class VenteController {

    private final ArticleAVendreService articleAVendreService;

    public VenteController(ArticleAVendreService articleAVendreService) {
        this.articleAVendreService = articleAVendreService;
    }

    @GetMapping("/vendre")
    public String afficherNouvelleVente(Model model) {
        model.addAttribute("article", new ArticleAVendre());
        // TODO: Update with correct method names from service for findAll()
        // model.addAttribute("categories", categorieService.listerCategorie());
        // model.addAttribute("adresses", adresseService.listerAdesses());
        // model.addAttribute("participant", utilisateurService.listerUtilisateur());
        return "nouvelle-vente";
    }

    @PostMapping("/vendre")
    public String vendre(
            @ModelAttribute("article") ArticleAVendre article,
            @RequestParam("action") String action) {
        if ("annuler".equals(action)) {
            return "redirect:/";
        }
        if ("annulerVente".equals(action)) {
            return "redirect:/";
        }
        // articleAVendreService.save(article);
        return "redirect:/vente/" + article.getId() + "/photo";
    }

    @GetMapping("/vendre/{id}/photo")
    public String afficherPagePhoto(@PathVariable Long id, Model model) {
        // TODO: check method name
        ArticleAVendre article = articleAVendreService.consulterVente(id); // findById()
        model.addAttribute("article", article);
        return "ajouter-photo";
    }

    @PostMapping("/vendre/{id}/photo")
    public String enregistrerPhoto(
            @PathVariable long id,
            @RequestParam("action") String action,
            @RequestParam(value = "photo", required = false) MultipartFile photo) throws IOException {
        if ("sansPhoto".equals(action)) {
            return "redirect:/accueil";
        }
        if ("enregistrer".equals(action)) {
            articleAVendreService.ajouterPhoto(id, photo);
            return "redirect:/accueil";
        }
        return "redirect:/accueil";
    }
}
