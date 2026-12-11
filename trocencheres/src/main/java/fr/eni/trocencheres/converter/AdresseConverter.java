package fr.eni.trocencheres.converter;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import fr.eni.trocencheres.bll.AdresseService;
import fr.eni.trocencheres.bo.Adresse;

@Component
public class AdresseConverter implements Converter<String, Adresse> {

    private final AdresseService adresseService;

    public AdresseConverter(AdresseService adresseService) {
        this.adresseService = adresseService;
    }

    @Override
    public Adresse convert(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        try {
            return adresseService.consulterAdresse(Long.parseLong(id));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Identifiant d'adresse invalide : " + id);
        }
    }
}
