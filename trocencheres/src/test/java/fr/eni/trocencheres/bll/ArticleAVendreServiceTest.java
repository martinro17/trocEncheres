package fr.eni.trocencheres.bll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import fr.eni.trocencheres.bo.ArticleAVendre;
import fr.eni.trocencheres.bo.Categorie;
import fr.eni.trocencheres.bo.Utilisateur;

class ArticleAVendreServiceTest extends BllTestBase {

	private final LocalDate aujourdhui = LocalDate.now();

	private Utilisateur vendeur;
	private Utilisateur alice;
	private Utilisateur bob;
	private Categorie categorie;

	@BeforeEach
	void preparer() {
		vendeur = creerUtilisateur("vend", 0); // 10 points
		alice = creerUtilisateur("alice", 100);
		bob = creerUtilisateur("bob", 100);
		categorie = creerCategorie();
	}

	// Mise en vente

	@Test
	void mettreEnVente_debutAujourdhui_statutEnCours() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui.plusDays(3), 15);

		ArticleAVendre en_base = articleDAO.findById(a.getId());
		assertEquals(ArticleAVendreService.STATUT_EN_COURS, en_base.getStatut());
		assertEquals(15, en_base.getPrixVente());
	}

	@Test
	void mettreEnVente_debutDemain_statutNonCommencee() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui.plusDays(1), aujourdhui.plusDays(3), 15);

		assertEquals(ArticleAVendreService.STATUT_NON_COMMENCEE, articleDAO.findById(a.getId()).getStatut());
	}

	@Test
	void mettreEnVente_debutDansLePasse_exception() {
		assertThrows(BusinessException.class,
				() -> creerArticle("Velo", vendeur, categorie, aujourdhui.minusDays(1), aujourdhui.plusDays(3), 15));
	}

	@Test
	void mettreEnVente_finNonPosterieureAuDebut_exception() {
		assertThrows(BusinessException.class,
				() -> creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui, 15));
	}

	@Test
	void mettreEnVente_sansRetrait_utiliseLAdresseDuVendeur() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui.plusDays(3), 15);

		assertEquals(vendeur.getAdresse().getId(), articleDAO.findById(a.getId()).getRetrait().getId());
	}

	// Modification / annulation

	@Test
	void modifierVente_avantLeDebut_appliqueLesNouvellesValeurs() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui.plusDays(1), aujourdhui.plusDays(4), 15);
		ArticleAVendre form = new ArticleAVendre();
		form.setPrixInitial(50);
		form.setDateDebutEncheres(aujourdhui.plusDays(2));
		form.setDateFinEncheres(aujourdhui.plusDays(8));

		articleService.modifierVente(articleDAO.findById(a.getId()), form);

		ArticleAVendre en_base = articleDAO.findById(a.getId());
		assertEquals(50, en_base.getPrixInitial());
		assertEquals(aujourdhui.plusDays(2), en_base.getDateDebutEncheres());
		assertEquals(ArticleAVendreService.STATUT_NON_COMMENCEE, en_base.getStatut());
	}

	@Test
	void modifierVente_enchereEnCours_exception() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui.plusDays(3), 15);

		assertThrows(BusinessException.class,
				() -> articleService.modifierVente(articleDAO.findById(a.getId()), new ArticleAVendre()));
	}

	@Test
	void annulerVente_avantLeDebut_statutAnnulee() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui.plusDays(1), aujourdhui.plusDays(4), 15);

		articleService.annulerVente(a.getId());

		assertEquals(ArticleAVendreService.STATUT_ANNULEE, articleDAO.findById(a.getId()).getStatut());
	}

	@Test
	void annulerVente_enchereEnCours_exception() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui.plusDays(3), 15);

		assertThrows(BusinessException.class, () -> articleService.annulerVente(a.getId()));
	}

	// Changements d'état automatiques

	@Test
	void activerVentes_dateDeDebutArrivee_passeEnCours() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui.plusDays(1), aujourdhui.plusDays(4), 15);
		forcer(a.getId(), x -> x.setDateDebutEncheres(aujourdhui)); // simule l'arrivée de la date

		int nombre = articleService.activerVentes();

		assertTrue(nombre >= 1);
		assertEquals(ArticleAVendreService.STATUT_EN_COURS, articleDAO.findById(a.getId()).getStatut());
	}

	@Test
	void activerVentes_dateDeDebutFuture_resteNonCommencee() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui.plusDays(2), aujourdhui.plusDays(4), 15);

		articleService.activerVentes();

		assertEquals(ArticleAVendreService.STATUT_NON_COMMENCEE, articleDAO.findById(a.getId()).getStatut());
	}

	@Test
	void cloturerVentes_dateDeFinPassee_passeCloturee() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui.plusDays(3), 15);
		forcer(a.getId(), x -> x.setDateFinEncheres(aujourdhui.minusDays(1)));

		int nombre = articleService.cloturerVentes();

		assertTrue(nombre >= 1);
		assertEquals(ArticleAVendreService.STATUT_CLOTUREE, articleDAO.findById(a.getId()).getStatut());
	}

	@Test
	void cloturerVentes_dateDeFinFuture_resteEnCours() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui.plusDays(3), 15);

		articleService.cloturerVentes();

		assertEquals(ArticleAVendreService.STATUT_EN_COURS, articleDAO.findById(a.getId()).getStatut());
	}

	// Gagnant et livraison

	@Test
	void gagnant_venteEnCours_vide() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui.plusDays(3), 15);
		enchereService.encherir(a.getId(), alice.getPseudo(), 20);

		assertTrue(articleService.gagnant(a.getId()).isEmpty());
	}

	@Test
	void gagnant_venteCloturee_meilleurEncherisseur() {
		ArticleAVendre a = articleClotureAvecOffres();

		assertEquals(bob.getPseudo(), articleService.gagnant(a.getId()).get().getPseudo());
	}

	@Test
	void gagnant_venteClotureeSansOffre_vide() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui.plusDays(3), 15);
		forcer(a.getId(), x -> x.setStatut(ArticleAVendreService.STATUT_CLOTUREE));

		assertTrue(articleService.gagnant(a.getId()).isEmpty());
	}

	@Test
	void livrer_succes_creditLeVendeur() {
		ArticleAVendre a = articleClotureAvecOffres(); // meilleure offre : 30

		articleService.livrer(a.getId(), vendeur.getPseudo());

		ArticleAVendre en_base = articleDAO.findById(a.getId());
		assertEquals(ArticleAVendreService.STATUT_LIVREE, en_base.getStatut());
		assertEquals(30, en_base.getPrixVente());
		assertEquals(40, credit(vendeur)); // 10 + 30
	}

	@Test
	void livrer_pasLeVendeur_exception() {
		ArticleAVendre a = articleClotureAvecOffres();

		assertThrows(BusinessException.class, () -> articleService.livrer(a.getId(), alice.getPseudo()));
		assertEquals(10, credit(vendeur));
	}

	@Test
	void livrer_venteNonCloturee_exception() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui.plusDays(3), 15);

		assertThrows(BusinessException.class, () -> articleService.livrer(a.getId(), vendeur.getPseudo()));
	}

	@Test
	void livrer_sansAcquereur_exception() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui.plusDays(3), 15);
		forcer(a.getId(), x -> x.setStatut(ArticleAVendreService.STATUT_CLOTUREE));

		assertThrows(BusinessException.class, () -> articleService.livrer(a.getId(), vendeur.getPseudo()));
	}

	// Filtres

	@Test
	void filtrer_ignoreAccentsEtCasse_etNeRetourneQueLesVentesEnCours() {
		ArticleAVendre enCours = creerArticle("Vélo de course", vendeur, categorie, aujourdhui, aujourdhui.plusDays(3),
				15);
		creerArticle("Vélo futur", vendeur, categorie, aujourdhui.plusDays(2), aujourdhui.plusDays(5), 15);

		List<ArticleAVendre> resultat = articleService.filtrer("VELO", categorie.getId());

		assertEquals(1, resultat.size());
		assertEquals(enCours.getId(), resultat.get(0).getId());
	}

	@Test
	void filtrer_nomInexistant_listeVide() {
		creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui.plusDays(3), 15);

		assertTrue(articleService.filtrer("zzzzintrouvable", categorie.getId()).isEmpty());
	}

	@Test
	void filtrerMesVentes_parStatut() {
		ArticleAVendre enCours = creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui.plusDays(3), 15);
		creerArticle("Futur", vendeur, categorie, aujourdhui.plusDays(2), aujourdhui.plusDays(5), 15);

		List<ArticleAVendre> resultat = articleService.filtrerMesVentes(vendeur.getPseudo(), "", 0,
				ArticleAVendreService.STATUT_EN_COURS);

		assertEquals(1, resultat.size());
		assertEquals(enCours.getId(), resultat.get(0).getId());
	}

	@Test
	void filtrerMesEncheresEnCours_retourneLesArticlesOuJAiEncheri() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui.plusDays(3), 15);
		enchereService.encherir(a.getId(), alice.getPseudo(), 20);
		enchereService.encherir(a.getId(), alice.getPseudo(), 25); // doublon à éliminer

		List<ArticleAVendre> resultat = articleService.filtrerMesEncheresEnCours(alice.getPseudo(), null, 0);

		assertEquals(1, resultat.size());
		assertEquals(a.getId(), resultat.get(0).getId());
		assertTrue(articleService.filtrerMesEncheresEnCours(bob.getPseudo(), null, 0).isEmpty());
	}

	@Test
	void filtrerMesEncheresRemportees_seulementLeGagnant() {
		ArticleAVendre a = articleClotureAvecOffres(); // alice 20, bob 30

		assertEquals(1, articleService.filtrerMesEncheresRemportees(bob.getPseudo(), null, 0).size());
		assertTrue(articleService.filtrerMesEncheresRemportees(alice.getPseudo(), null, 0).isEmpty());
		assertEquals(a.getId(), articleService.filtrerMesEncheresRemportees(bob.getPseudo(), null, 0).get(0).getId());
	}

	// Photo

	@Test
	void ajouterPhoto_fichierVide_exception() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui.plusDays(3), 15);
		MockMultipartFile vide = new MockMultipartFile("photo", "a.png", "image/png", new byte[0]);

		assertThrows(IllegalArgumentException.class, () -> articleService.ajouterPhoto(a.getId(), vide));
	}

	@Test
	void ajouterPhoto_formatInvalide_exception() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui.plusDays(3), 15);
		MockMultipartFile texte = new MockMultipartFile("photo", "a.txt", "text/plain", "abc".getBytes());

		assertThrows(IllegalArgumentException.class, () -> articleService.ajouterPhoto(a.getId(), texte));
	}

	// Vente clôturée : alice a offert 20, bob 30 (bob gagne).
	private ArticleAVendre articleClotureAvecOffres() {
		ArticleAVendre a = creerArticle("Velo", vendeur, categorie, aujourdhui, aujourdhui.plusDays(3), 15);
		enchereService.encherir(a.getId(), alice.getPseudo(), 20);
		enchereService.encherir(a.getId(), bob.getPseudo(), 30);
		forcer(a.getId(), x -> x.setStatut(ArticleAVendreService.STATUT_CLOTUREE));
		return a;
	}
}