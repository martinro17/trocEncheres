package fr.eni.trocencheres.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import fr.eni.trocencheres.bll.UtilisateurService;
import fr.eni.trocencheres.bo.Utilisateur;

@Controller
public class AccueilController {
	
	private final UtilisateurService utilisateurService;

	public AccueilController(UtilisateurService utilisateurService) {
	    this.utilisateurService = utilisateurService;
	}

	@GetMapping("/")
	public String afficherAccueil(
	        @RequestParam(name = "nomArticle", required = false) String nomArticle,
	        @RequestParam(name = "idCategorie", required = false) Long idCategorie,
	        Model model,
	        Principal principal) {
		
		System.out.println(">>> ARRIVÉE DANS ACCUEIL CONTROLLER <<<");
		
		if (principal != null) {
		    Utilisateur utilisateur = utilisateurService.findByEmail(principal.getName());

		    model.addAttribute("pseudo", utilisateur.getPseudo());
		    model.addAttribute("credit", utilisateur.getCredit());
		}
		
	    model.addAttribute("nomArticle", nomArticle);
	    model.addAttribute("categorie", idCategorie);

	    return "accueil";
	}
	
}