package fr.eni.trocencheres.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AccueilController {

	@GetMapping("/")
	public String afficherAccueil(
			@RequestParam(required = false) String nomArticle,
			@RequestParam(required = false) Long idCategorie,
			Model model) {
		model.addAttribute("nomArticle", nomArticle);
		model.addAttribute("categorie", idCategorie);

		return "accueil";
	}
}