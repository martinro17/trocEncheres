package fr.eni.trocencheres.bll;

import java.util.List;

import org.springframework.stereotype.Service;

import fr.eni.trocencheres.bo.Adresse;
import fr.eni.trocencheres.dal.AdresseDAO;

@Service
public class AdresseService {
    private final AdresseDAO adresseDAO;

    public AdresseService(AdresseDAO adresseDAO) {
        this.adresseDAO = adresseDAO;
    }

    public List<Adresse> listerAdresses() {
        return adresseDAO.findAll();
    }

    public Adresse consulterAdresse(long id) {
        Adresse adresse = adresseDAO.findById(id);
        if (adresse == null) {
            throw new BusinessException("Adresse introuvable.");
        }
        return adresse;
    }
}
