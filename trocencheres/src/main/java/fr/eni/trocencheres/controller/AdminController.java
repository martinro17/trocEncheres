
package fr.eni.trocencheres.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import fr.eni.trocencheres.bo.Categorie;
import fr.eni.trocencheres.bll.CategorieService;
import fr.eni.trocencheres.bll.UtilisateurService;
import fr.eni.trocencheres.bll.AnonymisationService;
import fr.eni.trocencheres.bll.BusinessException;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CategorieService categorieService;
    private final UtilisateurService utilisateurService;
    private final AnonymisationService anonymisationService;
    
    public AdminController(
            CategorieService categorieService,
            UtilisateurService utilisateurService,
            AnonymisationService anonymisationService) {

        this.categorieService = categorieService;
        this.utilisateurService = utilisateurService;
        this.anonymisationService = anonymisationService;
    }

    // PAGE D'ACCUEIL ADMINISTRATION

    @GetMapping({"", "/"})
    public String afficherAdmin() {
        return "admin";
    }

    // LISTE DES CATÉGORIES

    @GetMapping("/categories")
    public String afficherCategories(Model model) {
        List<Categorie> categories = categorieService.listerCategories();
        model.addAttribute("categories", categories);
        return "categories";
    }
    
    // LISTE DES UTILISATEURS
    @GetMapping("/utilisateurs")
    public String afficherUtilisateurs(Model model) {
        model.addAttribute("utilisateurs", utilisateurService.listerUtilisateurs());
        return "utilisateurs";
    }
    
	 // ANONYMISATION D'UN UTILISATEUR
	
	    @PostMapping("/utilisateurs/{pseudo}/anonymiser")
	    public String anonymiserUtilisateur(
	            @PathVariable("pseudo") String pseudo,
	            RedirectAttributes redirectAttributes) {
	
	        try {
	            anonymisationService.anonymiserCompte(pseudo);
	
	            redirectAttributes.addFlashAttribute(
	                    "success",
	                    "Le compte a bien été anonymisé.");
	
	        } catch (BusinessException e) {
	
	            redirectAttributes.addFlashAttribute(
	                    "erreur",
	                    e.getMessage());
	        }
	
	        return "redirect:/admin/utilisateurs";
	    }

    // FORMULAIRE D'AJOUT

    @GetMapping("/categories/ajouter")
    public String afficherFormulaireAjout(Model model) {
        model.addAttribute("categorie", new Categorie());
        return "categorie-formulaire";
    }

    // ENREGISTREMENT D'UNE CATÉGORIE

    @PostMapping("/categories/ajouter")
    public String ajouterCategorie(
            @Valid Categorie categorie,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "categorie-formulaire";
        }

        try {
            categorieService.creer(categorie);
            redirectAttributes.addFlashAttribute(
                    "success", "La catégorie a bien été ajoutée.");
            return "redirect:/admin/categories";

        } catch (BusinessException e) {
            model.addAttribute("erreur", e.getMessage());
            return "categorie-formulaire";
        }
    }

    // FORMULAIRE DE MODIFICATION

    @GetMapping("/categories/modifier/{id}")
    public String afficherFormulaireModification(
            @PathVariable("id") long id,
            Model model) {

        Categorie categorie = categorieService.consulterCategorie(id);
        model.addAttribute("categorie", categorie);
        return "categorie-formulaire";
    }

    // ENREGISTREMENT DE LA MODIFICATION

    @PostMapping("/categories/modifier/{id}")
    public String modifierCategorie(
            @PathVariable("id") long id,
            @Valid Categorie categorie,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        categorie.setId(id);

        if (bindingResult.hasErrors()) {
            return "categorie-formulaire";
        }

        try {
            categorieService.modifier(categorie);
            redirectAttributes.addFlashAttribute(
                    "success", "La catégorie a bien été modifiée.");
            return "redirect:/admin/categories";

        } catch (BusinessException e) {
            model.addAttribute("erreur", e.getMessage());
            return "categorie-formulaire";
        }
    }

    // SUPPRESSION

    @PostMapping("/categories/supprimer/{id}")
    public String supprimerCategorie(
            @PathVariable("id") long id,
            RedirectAttributes redirectAttributes) {

        try {
            categorieService.supprimer(id);
            redirectAttributes.addFlashAttribute(
                    "success", "La catégorie a bien été supprimée.");

        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute(
                    "erreur", e.getMessage());
        }

        return "redirect:/admin/categories";
    }
}
