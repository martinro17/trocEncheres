package fr.eni.trocencheres.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import fr.eni.trocencheres.bll.ArticleAVendreService;
import fr.eni.trocencheres.bll.UtilisateurService;
import fr.eni.trocencheres.bo.ArticleAVendre;
import fr.eni.trocencheres.bo.Utilisateur;

@Controller
public class AccueilController {
	
	private final UtilisateurService utilisateurService; //a supp
	private final ArticleAVendreService articleAVendreService;

	public AccueilController(UtilisateurService utilisateurService, 
			ArticleAVendreService articleAVendreService) {
	    this.utilisateurService = utilisateurService;
	    this.articleAVendreService = articleAVendreService;
	}

	@GetMapping("/")
	public String afficherAccueil(
	        @RequestParam(name = "nomArticle", required = false) String nomArticle,
	        @RequestParam(name = "idCategorie", required = false) Long idCategorie,
	        Model model,
	        Principal principal) { //a supp
		
		if (principal != null) {//a supprimer tout bloc
		    Utilisateur utilisateur = utilisateurService.findByEmail(principal.getName());

		    model.addAttribute("pseudo", utilisateur.getPseudo());
		    model.addAttribute("credit", utilisateur.getCredit());
		}
		
		List<ArticleAVendre> articles;
		long categorie = idCategorie == null ? 0L : idCategorie;
		if((nomArticle == null || nomArticle.isBlank()) && categorie == 0) {
			 articles = articleAVendreService.listerEncheresActives();
		} else {
			articles = articleAVendreService.filtrer(nomArticle, categorie);
		}
		
		model.addAttribute("articles", articles);
	    model.addAttribute("nomArticle", nomArticle);
	    model.addAttribute("categorie", idCategorie);

	    return "accueil";
	}
	
}