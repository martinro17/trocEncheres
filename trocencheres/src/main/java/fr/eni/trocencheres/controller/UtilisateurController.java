package fr.eni.trocencheres.controller;

import java.security.Principal;
import java.util.Objects;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import fr.eni.trocencheres.bll.BusinessException;
import fr.eni.trocencheres.bll.UtilisateurService;
import fr.eni.trocencheres.bo.Adresse;
import fr.eni.trocencheres.bo.Utilisateur;
import jakarta.validation.Valid;

@Controller
public class UtilisateurController {

	
	  private final UtilisateurService utilisateurService;
	  
	  public UtilisateurController(UtilisateurService utilisateurService) {
	  this.utilisateurService = utilisateurService; }
	 
	 
	
	@GetMapping("/inscription")
	public String afficherInscription(Model model) {

		Utilisateur utilisateur = new Utilisateur();
		utilisateur.setAdresse(new Adresse());

		model.addAttribute("utilisateur", utilisateur);

		return "inscription";
	}

	
	@PostMapping("/inscription")
	public String inscrireUtilisateur(
	        @Valid @ModelAttribute("utilisateur") Utilisateur utilisateur,
	        BindingResult bindingResult,
	        @RequestParam("confirmation") String confirmation,
	        Model model) {

	    System.out.println("1 - Arrivée dans le POST inscription");

	    if (bindingResult.hasErrors()) {
	        System.out.println("2 - Erreurs de validation : " + bindingResult.getAllErrors());
	        return "inscription";
	    }

	    if (!Objects.equals(utilisateur.getMotDePasse(), confirmation)) {
	        System.out.println("3 - Mots de passe différents");
	        model.addAttribute("erreur", "Les mots de passe ne correspondent pas");
	        return "inscription";
	    }

	    try {
	        System.out.println("4 - Appel du service inscription");
	        utilisateurService.inscrire(utilisateur);
	        System.out.println("5 - Inscription terminée");
	        return "redirect:/login";
	    }
	
		// TODO : Vérifier noms exceptions 
	    catch (BusinessException e) {
	        model.addAttribute("erreur", e.getMessage());
	        return "inscription";
	    }
	}

	@GetMapping("/login")
	public String afficherLogin() {
		return "login";
	}
	
	@GetMapping("/profil")
	public String afficherProfil(Model model, Principal principal) {

	    Utilisateur utilisateur = utilisateurService.findByEmail(principal.getName());

	    model.addAttribute("utilisateur", utilisateur);
	    model.addAttribute("pseudo", utilisateur.getPseudo());
	    model.addAttribute("credit", utilisateur.getCredit());

	    return "profil";
	} 

	@GetMapping("/profil/modifier")
	public String afficherModifierProfil(Model model, Principal principal) {

	    Utilisateur utilisateur = utilisateurService.findByEmail(principal.getName());

	    model.addAttribute("utilisateur", utilisateur);
	    model.addAttribute("pseudo", utilisateur.getPseudo());
	    model.addAttribute("credit", utilisateur.getCredit());

	    return "modifier-profil";
	}

	@PostMapping("/profil/modifier")
	public String modifierProfil(
	        @Valid @ModelAttribute("utilisateur") Utilisateur utilisateur,
	        BindingResult bindingResult,
	        Model model,
	        Principal principal) {

	    Utilisateur utilisateurConnecte =
	            utilisateurService.findByEmail(principal.getName());

	    model.addAttribute("pseudo", utilisateurConnecte.getPseudo());
	    model.addAttribute("credit", utilisateurConnecte.getCredit());

	    if (bindingResult.hasErrors()) {
	        return "modifier-profil";
	    }

	    try {
	    	utilisateurService.modifierProfil(utilisateurConnecte.getPseudo(), utilisateur);
	        return "redirect:/profil";

	    } catch (BusinessException e) {
	        model.addAttribute("erreur", e.getMessage());
	        return "modifier-profil";
	    }
	}
	
	@GetMapping("/profil/modifier-mdp")
	public String afficherModificationMdp() {
	    return "modifier-mdp";
	}
	
	@PostMapping("/profil/modifier-mdp")
	public String modifierMdp(
			@RequestParam("ancienMotDePasse") String ancienMotDePasse,
			@RequestParam("nouveauMotDePasse") String nouveauMotDePasse,
			@RequestParam("confirmation") String confirmation,
			Model model) {
		
	    // TODO : vérifier que l'ancien mot de passe est correct
	    // TODO : vérifier que le nouveau mot de passe et sa confirmation correspondent
	    // TODO : vérifier le format du nouveau mot de passe
	    // TODO : appeler la méthode du service d'Hélène pour modifier le mot de passe
	    // TODO : gérer les éventuelles exceptions
		
		return "redirect:/profil";
	}
	
	@GetMapping("/profil/supprimer")
	public String afficherSupprimerProfil() {
		return "supprimer";
	}
	
	@PostMapping("/profil/supprimer")
	public String supprimerProfil(
			@RequestParam("motDePasse") String motDePasse,
			Model model) {
		
	    // TODO : vérifier le mot de passe actuel
	    // TODO : supprimer le compte connecté
	    // TODO : déconnecter l'utilisateur
		return "redirect:/";
	}

}