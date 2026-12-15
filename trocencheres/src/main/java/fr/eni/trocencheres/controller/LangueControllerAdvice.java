
package fr.eni.trocencheres.controller;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class LangueControllerAdvice {

    @ModelAttribute
    public void ajouterUrlCourante(Model model, HttpServletRequest request) {

        String url = request.getRequestURI();
        String query = request.getQueryString();

        if (query != null && !query.isBlank()) {

            // On retire l'ancien paramètre lang s'il existe
            String[] parametres = query.split("&");
            StringBuilder autresParametres = new StringBuilder();

            for (String parametre : parametres) {
                if (!parametre.startsWith("lang=")) {
                    if (autresParametres.length() > 0) {
                        autresParametres.append("&");
                    }
                    autresParametres.append(parametre);
                }
            }

            if (autresParametres.length() > 0) {
                url += "?" + autresParametres;
            }
        }

        model.addAttribute("urlCourante", url);
    }
}
