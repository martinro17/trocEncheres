package fr.eni.trocencheres.controller;

import java.security.Principal;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import fr.eni.trocencheres.bll.UtilisateurService;
import fr.eni.trocencheres.bo.Utilisateur;

@ControllerAdvice
public class UtilisateurModelAdvice {
    private final UtilisateurService utilisateurService;

    public UtilisateurModelAdvice(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @ModelAttribute
    public void ajouterUtilisateurConnecte(Model model, Principal principal) {
        if (principal != null) {
            Utilisateur utilisateur = utilisateurService.findByEmail(principal.getName());
            model.addAttribute("pseudo", utilisateur.getPseudo());
            model.addAttribute("credit", utilisateur.getCredit());
        }
    }
}
