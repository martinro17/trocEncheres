package fr.eni.trocencheres.controller;

import java.security.Principal;
import java.util.Locale;
import java.util.Objects;

import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import fr.eni.trocencheres.bll.BusinessException;
import fr.eni.trocencheres.bll.UtilisateurService;
import fr.eni.trocencheres.bo.Adresse;
import fr.eni.trocencheres.bo.Utilisateur;
import fr.eni.trocencheres.validation.ValidationGroups;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class UtilisateurController {

    private final UtilisateurService utilisateurService;
    private final MessageSource messageSource;
    private final UserDetailsManager userDetailsManager;

    public UtilisateurController(
            UtilisateurService utilisateurService,
            MessageSource messageSource,
            UserDetailsManager userDetailsManager) {

        this.utilisateurService = utilisateurService;
        this.messageSource = messageSource;
        this.userDetailsManager = userDetailsManager;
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
            @Validated(ValidationGroups.Inscription.class) @ModelAttribute("utilisateur") Utilisateur utilisateur,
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
            @Validated(ValidationGroups.ModificationProfil.class) @ModelAttribute("utilisateur") Utilisateur utilisateur,
            BindingResult bindingResult,
            Model model,
            Principal principal,
            Authentication authentication,
            HttpServletRequest request,
            HttpServletResponse response,
            RedirectAttributes redirectAttributes) {

        // Récupérer l'utilisateur connecté
        Utilisateur utilisateurConnecte = utilisateurService.findByEmail(principal.getName());

        model.addAttribute("pseudo", utilisateurConnecte.getPseudo());
        model.addAttribute("credit", utilisateurConnecte.getCredit());

        // Vérifier les erreurs de validation
        if (bindingResult.hasErrors()) {
            return "modifier-profil";
        }

        try {
            // Enregistrer les modifications
            utilisateurService.modifierProfil(
                    utilisateurConnecte.getPseudo(), utilisateur);

            // Relire les données réellement enregistrées
            Utilisateur utilisateurVerifie = utilisateurService.consulterProfil(
                    utilisateurConnecte.getPseudo());

            // Recharger les informations de connexion avec le nouvel email
            UserDetails userDetails = userDetailsManager.loadUserByUsername(
                    utilisateurVerifie.getEmail());

            // Créer une nouvelle authentification
            Authentication nouvelleAuthentification = UsernamePasswordAuthenticationToken.authenticated(
                    userDetails,
                    authentication.getCredentials(),
                    userDetails.getAuthorities());

            // Conserver les détails de l'authentification
            ((UsernamePasswordAuthenticationToken) nouvelleAuthentification)
                    .setDetails(authentication.getDetails());

            // Actualiser le contexte de sécurité
            SecurityContext context = SecurityContextHolder.createEmptyContext();

            context.setAuthentication(nouvelleAuthentification);
            SecurityContextHolder.setContext(context);

            // Enregistrer le nouveau contexte dans la session
            new HttpSessionSecurityContextRepository()
                    .saveContext(context, request, response);

            // Préparer le message de confirmation
            redirectAttributes.addFlashAttribute("profilModifie", true);

            return "redirect:/profil/modifier";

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
            Principal principal,
            RedirectAttributes redirectAttributes) {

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
            return "modifier-mdp";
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

    @GetMapping("/profil/credits")
    public String afficherCredits() {
        return "credits";
    }

    @PostMapping("/profil/credits")
    public String acheterCredits(
            @RequestParam("montant") int montant,
            Model model,
            RedirectAttributes redirectAttributes,
            Principal principal) {
        Utilisateur utilisateur = utilisateurService.findByEmail(principal.getName());
        if (utilisateur == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        if (montant <= 0) {
            redirectAttributes.addFlashAttribute("erreur", "Le montant doit être supérieur à zéro.");
            return "redirect:/profil/credits";
        }
        try {
            utilisateurService.crediterSolde(utilisateur.getPseudo(), montant);
            redirectAttributes.addFlashAttribute("succes", "Crédits ajoutés avec succès !");
            return "redirect:/profil";
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/profil/credits";
        }
    }
}
