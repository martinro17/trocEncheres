package fr.eni.trocencheres.bll;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import fr.eni.trocencheres.bo.Categorie;
import fr.eni.trocencheres.dal.ArticleAVendreDAO;
import fr.eni.trocencheres.dal.CategorieDAO;

//Catégories : la liste sert à associer une catégorie à un article, 
//la création / modification / suppression est l'administration des catégories.

@Service
public class CategorieService {

	private static final Logger log = LoggerFactory.getLogger(CategorieService.class);

	private final CategorieDAO categorieDAO;
	private final ArticleAVendreDAO articleDAO;

	public CategorieService(CategorieDAO categorieDAO, ArticleAVendreDAO articleDAO) {
		this.categorieDAO = categorieDAO;
		this.articleDAO = articleDAO;
	}

	public List<Categorie> listerCategories() {
		log.debug("Liste des catégories demandée");
		return categorieDAO.findAll();
	}

	public Categorie consulterCategorie(long id) {
		Categorie categorie = categorieDAO.findById(id);
		if (categorie == null) {
			log.warn("Catégorie {} introuvable", id);
			throw new BusinessException("Catégorie introuvable.");
		}
		return categorie;
	}

	public void creer(Categorie categorie) {
		verifierLibelle(categorie);
		if (categorieDAO.findByLibelle(categorie.getLibelle()) != null) {
			log.warn("Création refusée : la catégorie '{}' existe déjà", categorie.getLibelle());
			throw new BusinessException("Cette catégorie existe déjà.");
		}
		categorieDAO.save(categorie);
		log.info("Catégorie créée : '{}'", categorie.getLibelle());
	}

	public void modifier(Categorie categorie) {
		verifierLibelle(categorie);
		consulterCategorie(categorie.getId());

		Categorie memeLibelle = categorieDAO.findByLibelle(categorie.getLibelle());
		if (memeLibelle != null && memeLibelle.getId() != categorie.getId()) {
			log.warn("Modification refusée : la catégorie '{}' existe déjà", categorie.getLibelle());
			throw new BusinessException("Cette catégorie existe déjà.");
		}
		categorieDAO.update(categorie);
		log.info("Catégorie {} modifiée : '{}'", categorie.getId(), categorie.getLibelle());
	}

	// Une catégorie encore utilisée par des articles ne peut pas être supprimée.
	public void supprimer(long id) {
		consulterCategorie(id);
		if (!articleDAO.findByCategorieId(id).isEmpty()) {
			log.warn("Suppression refusée : la catégorie {} est utilisée par des articles", id);
			throw new BusinessException("Cette catégorie est utilisée par des articles : suppression impossible.");
		}
		categorieDAO.deleteById(id);
		log.info("Catégorie {} supprimée", id);
	}

	private void verifierLibelle(Categorie categorie) {
		if (categorie == null || categorie.getLibelle() == null || categorie.getLibelle().isBlank()) {
			log.warn("Libellé de catégorie manquant");
			throw new BusinessException("Le libellé de la catégorie est obligatoire.");
		}
	}
}