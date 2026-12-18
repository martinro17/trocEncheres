
package fr.eni.trocencheres.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import fr.eni.trocencheres.bll.GestionCompteService;

@Controller
@RequestMapping("/admin/utilisateurs")
public class GestionCompteController {

    private final GestionCompteService gestionCompteService;

    public GestionCompteController(GestionCompteService gestionCompteService) {
        this.gestionCompteService = gestionCompteService;
    }

    @PostMapping("/{pseudo}/desactiver")
    public String desactiverCompte(
    		@PathVariable("pseudo") String pseudo,
            RedirectAttributes redirectAttributes) {

        gestionCompteService.desactiverCompte(pseudo);

        redirectAttributes.addFlashAttribute(
                "success", "Le compte a bien été désactivé."
        );

        return "redirect:/admin/utilisateurs";
    }

    @PostMapping("/{pseudo}/reactiver")
    public String reactiverCompte(
    		@PathVariable("pseudo") String pseudo,
            RedirectAttributes redirectAttributes) {

        gestionCompteService.reactiverCompte(pseudo);

        redirectAttributes.addFlashAttribute(
                "success", "Le compte a bien été réactivé."
        );

        return "redirect:/admin/utilisateurs";
    }
    
    @PostMapping("/{pseudo}/supprimer")
    public String supprimerCompte(
            @PathVariable("pseudo") String pseudo,
            RedirectAttributes redirectAttributes) {

        gestionCompteService.supprimerCompte(pseudo);

        redirectAttributes.addFlashAttribute(
                "success", "Le compte a bien été supprimé."
        );

        return "redirect:/admin/utilisateurs";
    }
}
