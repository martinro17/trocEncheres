package fr.eni.trocencheres.controller;

import java.security.Principal;
import java.util.Locale;
import java.util.Objects;

import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import fr.eni.trocencheres.bll.BusinessException;
import fr.eni.trocencheres.bll.UtilisateurService;
import fr.eni.trocencheres.bo.Adresse;
import fr.eni.trocencheres.bo.Utilisateur;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@Controller
public class UtilisateurController {

    private final UtilisateurService utilisateurService;
    private final MessageSource messageSource;

    public UtilisateurController(UtilisateurService utilisateurService, MessageSource messageSource) {
        this.utilisateurService = utilisateurService;
        this.messageSource = messageSource;
    }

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
            Model model,
            Locale locale) {

        if (bindingResult.hasErrors()) {
            return "inscription";
        }

        if (!Objects.equals(utilisateur.getMotDePasse(), confirmation)) {
            model.addAttribute("erreur",
                    messageSource.getMessage("register.passwordMismatch", null, locale));
            return "inscription";
        }

        try {
            utilisateurService.inscrire(utilisateur);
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
        model.addAttribute("monProfil", true);
        return "profil";
    }

    @GetMapping("/profil/{pseudo}")
    public String afficherProfilUtilisateur(
            @PathVariable("pseudo") String pseudo,
            Model model) {
        Utilisateur utilisateur = utilisateurService.consulterProfil(pseudo);
        if (utilisateur == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("utilisateur", utilisateur);
        model.addAttribute("pseudo", utilisateur.getPseudo());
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

        Utilisateur utilisateurConnecte = utilisateurService.findByEmail(principal.getName());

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
            Model model,
            Principal principal) {

        // Récupérer l'utilisateur connecté
        Utilisateur utilisateur = utilisateurService.findByEmail(principal.getName());

        try {
            // Vérifier que le nouveau mot de passe et sa confirmation correspondent
            if (!nouveauMotDePasse.equals(confirmation)) {
                throw new BusinessException("Les mots de passe ne sont pas identiques.");
            }

            // Modifier le mot de passe via le service
            utilisateurService.modifierMotDePasse(
                    utilisateur.getPseudo(),
                    ancienMotDePasse,
                    nouveauMotDePasse);

            return "redirect:/profil";

        } catch (BusinessException e) {
            model.addAttribute("erreur", e.getMessage());
            return "modifier-mot-de-passe";
        }
    }

    @GetMapping("/profil/supprimer")
    public String afficherSupprimerProfil() {
        return "supprimer";
    }

    @PostMapping("/profil/supprimer")
    public String supprimerProfil(
            @RequestParam("motDePasse") String motDePasse,
            Model model,
            Principal principal,
            Authentication authentication,
            HttpServletRequest request,
            HttpServletResponse response) {

        // Récupérer l'utilisateur connecté grâce à son email
        Utilisateur utilisateur = utilisateurService.findByEmail(principal.getName());

        try {
            // Vérifier le mot de passe et supprimer le compte
            utilisateurService.supprimerCompte(utilisateur.getPseudo(), motDePasse);

            // Déconnecter l'utilisateur
            new SecurityContextLogoutHandler().logout(request, response, authentication);

            return "redirect:/";

        } catch (BusinessException e) {
            model.addAttribute("erreur", e.getMessage());
            return "supprimer";
        }
    }

}
