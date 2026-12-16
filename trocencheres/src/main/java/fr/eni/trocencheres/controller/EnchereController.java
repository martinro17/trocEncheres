package fr.eni.trocencheres.controller;

import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import fr.eni.trocencheres.bll.ArticleAVendreService;
import fr.eni.trocencheres.bll.BusinessException;
import fr.eni.trocencheres.bll.EnchereService;
import fr.eni.trocencheres.bll.UtilisateurService;
import fr.eni.trocencheres.bo.ArticleAVendre;
import fr.eni.trocencheres.bo.Utilisateur;

@Controller
@RequestMapping("/encheres")
public class EnchereController {

    private final ArticleAVendreService articleAVendreService;
    private final EnchereService enchereService;
    private final UtilisateurService utilisateurService;

    public EnchereController(ArticleAVendreService articleAVendreService, EnchereService enchereService,
            UtilisateurService utilisateurService) {
        this.articleAVendreService = articleAVendreService;
        this.enchereService = enchereService;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping("/{id}")
    public String afficherEnchere(
            @PathVariable("id") long idArticle,
            Model model,
            Authentication authentication) {
        ArticleAVendre article = articleAVendreService.consulterVente(idArticle);
        if (article == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Article introuvable");
        }
        // model.addAttribute("idEnchere", idEnchere);
        // model.addAttribute("encheres", enchereService.listerEncheres(idArticle));
        model.addAttribute("article", article);
        model.addAttribute("meilleureOffre", enchereService.meilleureOffre(idArticle).orElse(null));
        model.addAttribute("gagant", articleAVendreService.gagnant(idArticle).orElse(null));
        model.addAttribute("encherisseurs", enchereService.listerEncherisseurs(idArticle));
        model.addAttribute("now", LocalDate.now());
        if (authentication != null && authentication.isAuthenticated()) {
            model.addAttribute("monCredit", utilisateurService.findByEmail(authentication.getName()).getCredit());
        } else {
            model.addAttribute("monCredit", 0);
        }
        boolean maVente = false;
        if (authentication != null && authentication.isAuthenticated()) {
            Utilisateur utilisateur = utilisateurService.findByEmail(authentication.getName());
            maVente = utilisateur != null
                    && article.getVendeur() != null
                    && article.getVendeur().getPseudo().equals(utilisateur.getPseudo());
        }
        model.addAttribute("maVente", maVente);
        return "detail-enchere";
    }

    @PostMapping("/{id}")
    public String placerEnchere(
            @PathVariable("id") long id,
            @RequestParam int montant,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        try {
            String email = authentication.getName();
            Utilisateur utilisateur = utilisateurService.findByEmail(email);
            if (utilisateur == null) {
                throw new BusinessException("Utilisateur introuvable.");
            }
            String pseudo = utilisateur.getPseudo();
            enchereService.encherir(id, pseudo, montant);
            redirectAttributes.addFlashAttribute(
                    "success",
                    "Votre enchère a été enregistrée !");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute(
                    "erreur",
                    e.getMessage());
        }
        return "redirect:/encheres/" + id;
    }

    @PostMapping("/{id}/livrer")
    public String livrer(
            @PathVariable("id") long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        try {
            Utilisateur vendeur = utilisateurService.findByEmail(authentication.getName());
            if (vendeur == null) {
                throw new BusinessException("Utilisateur introuvable.");
            }
            articleAVendreService.livrer(id, vendeur.getPseudo());
            redirectAttributes.addFlashAttribute(
                    "success",
                    "Le retrait a été confirmé. Les points ont été crédités à votre compte.");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/";
    }
}
