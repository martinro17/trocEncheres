package fr.eni.trocencheres.bll;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import fr.eni.trocencheres.bo.Adresse;
import fr.eni.trocencheres.dal.AdresseDAO;

@Service
public class AdresseService {

	private static final Logger log = LoggerFactory.getLogger(AdresseService.class);

	private final AdresseDAO adresseDAO;

	public AdresseService(AdresseDAO adresseDAO) {
		this.adresseDAO = adresseDAO;
	}

	public List<Adresse> listerAdresses() {
		log.debug("Liste des adresses demandée");
		return adresseDAO.findAll();
	}

	public Adresse consulterAdresse(long id) {
		Adresse adresse = adresseDAO.findById(id);
		if (adresse == null) {
			log.warn("Adresse introuvable pour l'id {}", id);
			throw new BusinessException("Adresse introuvable.");
		}
		return adresse;
	}
}