package fr.eni.trocencheres.bll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import fr.eni.trocencheres.bo.ArticleAVendre;
import fr.eni.trocencheres.bo.Categorie;
import fr.eni.trocencheres.bo.Utilisateur;

class AnonymisationServiceTest extends BllTestBase {

	@Autowired
	private AnonymisationService anonymisationService;

	private final LocalDate aujourdhui = LocalDate.now();

	private Utilisateur vendeur;
	private Utilisateur alice;
	private Categorie categorie;

	@BeforeEach
	void preparer() {
		vendeur = creerUtilisateur("vend", 0);
		alice = creerUtilisateur("alice", 100); // 110 points
		categorie = creerCategorie();
	}

	@Test
	void anonymiserCompte_neutraliseLesDonneesPersonnelles() {
		anonymisationService.anonymiserCompte(vendeur.getPseudo());

		Utilisateur apres = utilisateurDAO.findById(vendeur.getPseudo());
		assertEquals("Anonymise", apres.getNom());
		assertEquals("Anonymise", apres.getPrenom());
		assertTrue(apres.getEmail().startsWith("anonyme-"));
		assertNull(apres.getTelephone());
		assertEquals(0, apres.getCredit());
		assertFalse(apres.isAdmin());
		assertNotEquals(vendeur.getAdresse().getId(), apres.getAdresse().getId());
	}

	@Test
	void anonymiserCompte_venteNonCommencee_annulee() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui.plusDays(2), aujourdhui.plusDays(5), 10);

		anonymisationService.anonymiserCompte(vendeur.getPseudo());

		assertEquals(ArticleAVendreService.STATUT_ANNULEE, articleDAO.findById(a.getId()).getStatut());
	}

	@Test
	void anonymiserCompte_venteEnCoursAvecOffre_annuleeEtEncherisseurRembourse() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui.plusDays(5), 10);
		enchereService.encherir(a.getId(), alice.getPseudo(), 20);
		assertEquals(90, credit(alice));

		anonymisationService.anonymiserCompte(vendeur.getPseudo());

		assertEquals(ArticleAVendreService.STATUT_ANNULEE, articleDAO.findById(a.getId()).getStatut());
		assertEquals(110, credit(alice));
	}

	@Test
	void anonymiserCompte_venteEnCoursSansOffre_annulee() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui.plusDays(5), 10);

		anonymisationService.anonymiserCompte(vendeur.getPseudo());

		assertEquals(ArticleAVendreService.STATUT_ANNULEE, articleDAO.findById(a.getId()).getStatut());
	}

	@Test
	void anonymiserCompte_venteCloturee_nonTouchee() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui.plusDays(5), 10);
		forcer(a.getId(), x -> x.setStatut(ArticleAVendreService.STATUT_CLOTUREE));

		anonymisationService.anonymiserCompte(vendeur.getPseudo());

		assertEquals(ArticleAVendreService.STATUT_CLOTUREE, articleDAO.findById(a.getId()).getStatut());
	}
}