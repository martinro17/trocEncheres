package fr.eni.trocencheres.bll;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import fr.eni.trocencheres.bo.Adresse;
import fr.eni.trocencheres.bo.Utilisateur;

class UtilisateurServiceTest extends BllTestBase {

	private Utilisateur formulaire(String pseudo, String email, String motDePasse) {
		Utilisateur u = new Utilisateur();
		u.setPseudo(pseudo);
		u.setNom("Nom");
		u.setPrenom("Prenom");
		u.setEmail(email);
		u.setTelephone("0102030405");
		u.setMotDePasse(motDePasse);
		u.setAdresse(new Adresse("10 rue de test", "44000", "Nantes"));
		return u;
	}

	private String pseudoUnique() {
		return "u" + UUID.randomUUID().toString().substring(0, 8);
	}

	// Inscription

	@Test
	void inscrire_valide_creditInitialMotDePasseChiffreNonAdmin() {
		Utilisateur u = creerUtilisateur("insc", 0);

		assertEquals(UtilisateurService.CREDIT_INITIAL, u.getCredit());
		assertFalse(u.isAdmin());
		assertNotEquals(MOT_DE_PASSE, u.getMotDePasse());
		assertTrue(u.getAdresse().getId() > 0);
	}

	@Test
	void inscrire_pseudoDejaUtilise_exception() {
		Utilisateur existant = creerUtilisateur("dup", 0);
		Utilisateur doublon = formulaire(existant.getPseudo(), pseudoUnique() + "@test.fr", MOT_DE_PASSE);

		assertThrows(BusinessException.class, () -> utilisateurService.inscrire(doublon));
	}

	@Test
	void inscrire_emailDejaUtilise_exception() {
		Utilisateur existant = creerUtilisateur("dup", 0);
		Utilisateur doublon = formulaire(pseudoUnique(), existant.getEmail(), MOT_DE_PASSE);

		assertThrows(BusinessException.class, () -> utilisateurService.inscrire(doublon));
	}

	@ParameterizedTest
	@ValueSource(strings = { "Ab1!", // trop court
			"Abcdefghijk1!abcdefghi", // trop long (22)
			"motdepasse1!", // pas de majuscule
			"Motdepasse!!", // pas de chiffre
			"Motdepasse12" // pas de caractère spécial
	})
	void inscrire_motDePasseInvalide_exception(String motDePasse) {
		String pseudo = pseudoUnique();
		Utilisateur u = formulaire(pseudo, pseudo + "@test.fr", motDePasse);

		assertThrows(BusinessException.class, () -> utilisateurService.inscrire(u));
	}

	// Profil

	@Test
	void modifierProfil_conserveMotDePasseCreditEtPseudo() {
		Utilisateur u = creerUtilisateur("prof", 50); // 60 points
		String ancienHash = u.getMotDePasse();

		Utilisateur form = formulaire("ignore", u.getEmail(), "ignore");
		form.setNom("NouveauNom");

		utilisateurService.modifierProfil(u.getPseudo(), form);

		Utilisateur apres = utilisateurDAO.findById(u.getPseudo());
		assertEquals("NouveauNom", apres.getNom());
		assertEquals(60, apres.getCredit());
		assertEquals(ancienHash, apres.getMotDePasse());
	}

	@Test
	void modifierProfil_emailDUnAutreCompte_exception() {
		Utilisateur u = creerUtilisateur("prof", 0);
		Utilisateur autre = creerUtilisateur("autre", 0);
		Utilisateur form = formulaire("ignore", autre.getEmail(), "ignore");

		assertThrows(BusinessException.class, () -> utilisateurService.modifierProfil(u.getPseudo(), form));
	}

	// Crédit

	@Test
	void crediterSolde_pointsPositifs_ajouteAuCredit() {
		Utilisateur u = creerUtilisateur("cred", 0);

		utilisateurService.crediterSolde(u.getPseudo(), 25);

		assertEquals(35, credit(u));
	}

	@ParameterizedTest
	@ValueSource(ints = { 0, -5 })
	void crediterSolde_pointsNulsOuNegatifs_exception(int points) {
		Utilisateur u = creerUtilisateur("cred", 0);

		assertThrows(BusinessException.class, () -> utilisateurService.crediterSolde(u.getPseudo(), points));
		assertEquals(10, credit(u));
	}

	// Mot de passe et suppression

	@Test
	void modifierMotDePasse_ancienCorrect_nouveauMotDePasseActif() {
		Utilisateur u = creerUtilisateur("mdp", 0);

		utilisateurService.modifierMotDePasse(u.getPseudo(), MOT_DE_PASSE, "Nouveau1!pass");

		// Le nouveau mot de passe est maintenant l'ancien : cet appel doit réussir
		assertDoesNotThrow(() -> utilisateurService.modifierMotDePasse(u.getPseudo(), "Nouveau1!pass", "Encore1!pass"));
	}

	@Test
	void modifierMotDePasse_ancienIncorrect_exception() {
		Utilisateur u = creerUtilisateur("mdp", 0);

		assertThrows(BusinessException.class,
				() -> utilisateurService.modifierMotDePasse(u.getPseudo(), "Faux1!faux", "Nouveau1!pass"));
	}

	@Test
	void modifierMotDePasse_nouveauInvalide_exception() {
		Utilisateur u = creerUtilisateur("mdp", 0);

		assertThrows(BusinessException.class,
				() -> utilisateurService.modifierMotDePasse(u.getPseudo(), MOT_DE_PASSE, "court"));
	}

	@Test
	void supprimerCompte_motDePasseIncorrect_exception() {
		Utilisateur u = creerUtilisateur("sup", 0);

		assertThrows(BusinessException.class, () -> utilisateurService.supprimerCompte(u.getPseudo(), "Faux1!faux"));
		assertNotNull(utilisateurDAO.findById(u.getPseudo()));
	}
}