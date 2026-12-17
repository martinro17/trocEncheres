package fr.eni.trocencheres.bll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.eni.trocencheres.bo.ArticleAVendre;
import fr.eni.trocencheres.bo.Categorie;
import fr.eni.trocencheres.bo.Enchere;
import fr.eni.trocencheres.bo.Utilisateur;

class EnchereServiceTest extends BllTestBase {

	private Utilisateur vendeur;
	private Utilisateur alice;
	private Utilisateur bob;
	private ArticleAVendre article;

	@BeforeEach
	void preparer() {
		vendeur = creerUtilisateur("vend", 0);
		alice = creerUtilisateur("alice", 100); // 110 points
		bob = creerUtilisateur("bob", 100); // 110 points
		Categorie categorie = creerCategorie();
		article = creerArticle("Velo", vendeur, categorie, LocalDate.now(), LocalDate.now().plusDays(5), 10);
	}

	@Test
	void encherir_premiereOffre_debiteLEncherisseur() {
		enchereService.encherir(article.getId(), alice.getPseudo(), 20);

		assertEquals(90, credit(alice));
		assertEquals(20, articleDAO.findById(article.getId()).getPrixVente());
	}

	@Test
	void encherir_nouvelEncherisseur_rembourseLAncien() {
		enchereService.encherir(article.getId(), alice.getPseudo(), 20);
		enchereService.encherir(article.getId(), bob.getPseudo(), 30);

		assertEquals(110, credit(alice));
		assertEquals(80, credit(bob));
	}

	@Test
	void encherir_memePersonneSurencherit_creditCorrect() {
		enchereService.encherir(article.getId(), alice.getPseudo(), 20);
		enchereService.encherir(article.getId(), alice.getPseudo(), 40);

		assertEquals(70, credit(alice)); // 110 - 40
	}

	@Test
	void encherir_offreTropBasse_exceptionEtAucunDebit() {
		// prix de départ 10 : il faut au moins 11
		assertThrows(BusinessException.class, () -> enchereService.encherir(article.getId(), alice.getPseudo(), 10));

		assertEquals(110, credit(alice));
		assertTrue(enchereService.meilleureOffre(article.getId()).isEmpty());
	}

	@Test
	void encherir_offreInferieureALaMeilleure_exception() {
		enchereService.encherir(article.getId(), alice.getPseudo(), 30);

		assertThrows(BusinessException.class, () -> enchereService.encherir(article.getId(), bob.getPseudo(), 30));
		assertEquals(110, credit(bob));
	}

	@Test
	void encherir_creditInsuffisant_exceptionEtAucunDebit() {
		assertThrows(BusinessException.class, () -> enchereService.encherir(article.getId(), alice.getPseudo(), 5000));

		assertEquals(110, credit(alice));
	}

	@Test
	void encherir_enchereNonCommencee_exception() {
		ArticleAVendre futur = creerArticle("Futur", vendeur, creerCategorie(), LocalDate.now().plusDays(2),
				LocalDate.now().plusDays(6), 10);

		assertThrows(BusinessException.class, () -> enchereService.encherir(futur.getId(), alice.getPseudo(), 20));
	}

	@Test
	void encherir_dateDeFinDepassee_exception() {
		forcer(article.getId(), a -> a.setDateFinEncheres(LocalDate.now().minusDays(1)));

		assertThrows(BusinessException.class, () -> enchereService.encherir(article.getId(), alice.getPseudo(), 20));
	}

	@Test
	void meilleureOffre_retourneLaPlusHaute() {
		enchereService.encherir(article.getId(), alice.getPseudo(), 20);
		enchereService.encherir(article.getId(), bob.getPseudo(), 30);

		assertEquals(30, enchereService.meilleureOffre(article.getId()).get().getMontant());
	}

	@Test
	void listerEncheres_trieesDeLaPlusHauteALaPlusBasse() {
		enchereService.encherir(article.getId(), alice.getPseudo(), 20);
		enchereService.encherir(article.getId(), bob.getPseudo(), 30);

		List<Enchere> encheres = enchereService.listerEncheres(article.getId());

		assertEquals(2, encheres.size());
		assertEquals(30, encheres.get(0).getMontant());
		assertEquals(20, encheres.get(1).getMontant());
	}

	@Test
	void listerEncherisseurs_uneLigneParPersonne() {
		enchereService.encherir(article.getId(), alice.getPseudo(), 20);
		enchereService.encherir(article.getId(), bob.getPseudo(), 30);
		enchereService.encherir(article.getId(), alice.getPseudo(), 40);

		List<Enchere> encherisseurs = enchereService.listerEncherisseurs(article.getId());

		assertEquals(2, encherisseurs.size());
		assertEquals(alice.getPseudo(), encherisseurs.get(0).getAcquereur().getPseudo());
		assertEquals(40, encherisseurs.get(0).getMontant());
	}
}