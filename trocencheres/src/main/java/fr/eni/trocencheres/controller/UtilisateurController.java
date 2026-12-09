package fr.eni.trocencheres.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import fr.eni.trocencheres.bo.Utilisateur;
import jakarta.validation.Valid;

@Controller
public class UtilisateurController {

	private final UtilisateurService utilisateurService;

	public UtilisateurController(UtilisateurService utilisateurService) {
		this.utilisateurService = utilisateurService;
	}

	@GetMapping("/inscription")
	public String afficherInscription() {

		return "inscription";
	}

	@PostMapping("/inscription")
	public String inscrireUtilisateur(@ModelAttribute Utilisateur utilisateur, Model model) {

		// Vérifier nom méthode service
		try {
			utilisateurService.inscrireUtilisateur(utilisateur);
			return "redirect:/connexion";

		} catch (PseudoDejaUtiliseException e) {
			model.addAttribute("erreur", "Ce pseudo est déjà utilisé.");
			return "inscription";
		}
	}

	@GetMapping("/profil")
	public String afficherProfil() {

		return "profil";
	}

	@GetMapping("/profil/{id:\\d+}")
	public String afficherProfilUtilisateur(@PathVariable("id") long idUtilisateur, Model model) {
		model.addAttribute("idUtilisateur", idUtilisateur);

		return "profil";
	}

	@GetMapping("/profil/modifier")
	public String afficherModificationProfil(Model model) {
		// Vérifier nom méthode service
		Utilisateur utilisateur = utilisateurService.recupererProfilConnecte();
		model.addAttribute("utilisateur", utilisateur);
		return "modifier-profil";
	}

	@PostMapping("/profil/modifier")
	public String modifierProfil(@Valid @ModelAttribute Utilisateur utilisateur, BindingResult bindingResult,
			Model model) {

		if (bindingResult.hasErrors()) {
			// Réalimenter le Model
			return "modifier-profil";
		}

		// Vérifier nom méthode service
		try {
			utilisateurService.modifierInfosPerso(utilisateur);
			return "redirect:/profil";

		} catch (EmailDejaUtiliseException e) {
			model.addAttribute("erreur", "Cette adresse mail est déjà utilisée.");
			// Réalimenter le Model
			return "modifier-profil";
		}
	}

}
