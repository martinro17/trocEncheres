package fr.eni.trocencheres.converter;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import fr.eni.trocencheres.bll.CategorieService;
import fr.eni.trocencheres.bo.Categorie;

@Component
public class CategorieConverter implements Converter<String, Categorie> {

    private final CategorieService categorieService;

    public CategorieConverter(CategorieService categorieService) {
        this.categorieService = categorieService;
    }

    @Override
    public Categorie convert(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }

        return categorieService.consulterCategorie(Integer.parseInt(id));
    }
}
