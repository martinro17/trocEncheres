package fr.eni.trocencheres.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class EnchereController {
	
	@GetMapping("/encheres/{id}")
	public String afficherEnchere(
			@PathVariable("id") long idEnchere,
			Model model) {
		model.addAttribute("idEnchere",idEnchere);
		
		return "detail-enchere";
	}

}
