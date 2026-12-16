package fr.eni.trocencheres.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import fr.eni.trocencheres.bll.BusinessException;

@ControllerAdvice
public class GestionnaireExceptions {

	private static final Logger log = LoggerFactory.getLogger(GestionnaireExceptions.class);

	// Règle de gestion non respectée : on montre le message à l'utilisateur
	@ExceptionHandler(BusinessException.class)
	public String gererMetier(BusinessException e, Model model) {
		log.warn("Règle métier non respectée : {}", e.getMessage());
		model.addAttribute("erreur", e.getMessage());
		return "erreur";
	}

	// Toute autre erreur inattendue : message générique, détail dans les logs
	@ExceptionHandler(RuntimeException.class)
	public String gererRuntime(RuntimeException e, Model model) {
		log.error("Erreur inattendue", e);
		model.addAttribute("erreur", "Une erreur est survenue, veuillez réessayer.");
		return "erreur";
	}
}