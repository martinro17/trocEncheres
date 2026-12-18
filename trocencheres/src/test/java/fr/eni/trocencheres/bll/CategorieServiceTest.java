package fr.eni.trocencheres.bll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import fr.eni.trocencheres.bo.Categorie;
import fr.eni.trocencheres.bo.Utilisateur;

class CategorieServiceTest extends BllTestBase {

	private String libelleUnique() {
		return "Cat-" + UUID.randomUUID();
	}

	@Test
	void creer_valide_categorieEnregistree() {
		String libelle = libelleUnique();

		categorieService.creer(new Categorie(libelle));

		assertNotNull(categorieDAO.findByLibelle(libelle));
	}

	@Test
	void creer_libelleDejaExistant_exception() {
		String libelle = libelleUnique();
		categorieService.creer(new Categorie(libelle));

		assertThrows(BusinessException.class, () -> categorieService.creer(new Categorie(libelle)));
	}

	@Test
	void creer_sansLibelle_exception() {
		assertThrows(BusinessException.class, () -> categorieService.creer(new Categorie()));
	}

	@Test
	void modifier_nouveauLibelle_appliquee() {
		Categorie c = creerCategorie();
		String nouveau = libelleUnique();

		categorieService.modifier(new Categorie(c.getId(), nouveau));

		assertEquals(nouveau, categorieService.consulterCategorie(c.getId()).getLibelle());
	}

	@Test
	void modifier_libelleDUneAutreCategorie_exception() {
		Categorie a = creerCategorie();
		Categorie b = creerCategorie();

		assertThrows(BusinessException.class,
				() -> categorieService.modifier(new Categorie(b.getId(), a.getLibelle())));
	}

	@Test
	void supprimer_categorieUtilisee_exception() {
		Categorie c = creerCategorie();
		Utilisateur vendeur = creerUtilisateur("vend", 0);
		creerArticle("Velo", vendeur, c, LocalDate.now(), LocalDate.now().plusDays(3), 10);

		assertThrows(BusinessException.class, () -> categorieService.supprimer(c.getId()));
	}

	@Test
	void supprimer_categorieLibre_supprimee() {
		Categorie c = creerCategorie();

		categorieService.supprimer(c.getId());

		// Selon ton DAO, un id inconnu lève une BusinessException ou une exception du
		// DAO
		assertThrows(Exception.class, () -> categorieService.consulterCategorie(c.getId()));
	}
}