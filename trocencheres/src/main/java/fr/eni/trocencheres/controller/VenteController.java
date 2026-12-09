package fr.eni.trocencheres.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class VenteController {

	@GetMapping("/vendre")
	public String afficherFormulaireVente() {
		return "vendre";
	}
	
}
