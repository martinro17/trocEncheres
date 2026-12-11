package fr.eni.trocencheres.dal.impl;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import fr.eni.trocencheres.bo.Adresse;
import fr.eni.trocencheres.bo.Utilisateur;
import fr.eni.trocencheres.dal.UtilisateurDAO;

@SpringBootTest
@Transactional
class UtilisateurDAOImplTest {

    @Autowired
    private UtilisateurDAO utilisateurDAO;

    @Test
    void testFindAll() {
        // Act
        List<Utilisateur> utilisateurs = utilisateurDAO.findAll();
        // Assert
        assertNotNull(utilisateurs);
    }

    @Test
    void testFindById() {
        // Arrange
        String pseudo = "coach_titi";
        // Act
        Utilisateur utilisateur = utilisateurDAO.findById(pseudo);
        // Assert
        assertNotNull(utilisateur);
        assertEquals(pseudo, utilisateur.getPseudo());
    }

    @Test
    void testFindByEmail() {
        // Arrange
        String email = "titi@campus-eni.fr";
        // Act
        Utilisateur utilisateur = utilisateurDAO.findByEmail(email);
        // Assert
        assertNotNull(utilisateur);
        assertEquals(email, utilisateur.getEmail());
    }

    @Test
    void testExistsByEmail() {
        // Arrange
        String email = "titi@campus-eni.fr";
        // Act
        boolean exists = utilisateurDAO.existsByEmail(email);
        // Assert
        assertTrue(exists);
    }

    @Test
    void testExistsByPseudo() {
        // Arrange
        String pseudo = "coach_titi";
        // Act
        boolean exists = utilisateurDAO.existsByPseudo(pseudo);
        // Assert
        assertTrue(exists);
    }

    @Test
    void testSave() {
        // Arrange
        Adresse adresse = new Adresse();
        adresse.setId(1L);
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setPseudo("test_user");
        utilisateur.setNom("Test");
        utilisateur.setPrenom("Utilisateur");
        utilisateur.setEmail("test_user@test.com");
        utilisateur.setTelephone("0600000000");
        utilisateur.setMotDePasse("password123");
        utilisateur.setCredit(100);
        utilisateur.setAdmin(false);
        utilisateur.setAdresse(adresse);
        // Act
        utilisateurDAO.save(utilisateur);
        // Assert
        Utilisateur result = utilisateurDAO.findById("test_user");
        assertNotNull(result);
        assertEquals("test_user", result.getPseudo());
        assertEquals("Test", result.getNom());
        assertEquals("Utilisateur", result.getPrenom());
        assertEquals("test_user@test.com", result.getEmail());
        assertEquals("0600000000", result.getTelephone());
        assertEquals(100, result.getCredit());
        assertFalse(result.isAdmin());
        assertEquals(1L, result.getAdresse().getId());
    }

    @Test
    void testDeleteById() {
        // Arrange
        Adresse adresse = new Adresse();
        adresse.setId(1L);
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setPseudo("test_delete_user");
        utilisateur.setNom("Test");
        utilisateur.setPrenom("Delete");
        utilisateur.setEmail("test_delete@test.com");
        utilisateur.setTelephone("0600000000");
        utilisateur.setMotDePasse("password123");
        utilisateur.setCredit(100);
        utilisateur.setAdmin(false);
        utilisateur.setAdresse(adresse);
        utilisateurDAO.save(utilisateur);
        // Act
        utilisateurDAO.deleteById("test_delete_user");
        // Assert
        assertFalse(utilisateurDAO.existsByPseudo("test_delete_user"));
    }

    @Test
    void testUpdate() {
        // Arrange
        String pseudo = "coach_titi";
        Utilisateur utilisateur = utilisateurDAO.findById(pseudo);
        utilisateur.setNom("Nom modifié");
        utilisateur.setPrenom("Prénom modifié");
        utilisateur.setEmail("nouveau_email@test.com");
        utilisateur.setTelephone("0612345678");
        utilisateur.setCredit(200);
        utilisateur.setAdmin(true);
        // Act
        utilisateurDAO.update(utilisateur);
        // Assert
        Utilisateur result = utilisateurDAO.findById(pseudo);
        assertNotNull(result);
        assertEquals("Nom modifié", result.getNom());
        assertEquals("Prénom modifié", result.getPrenom());
        assertEquals("nouveau_email@test.com", result.getEmail());
        assertEquals("0612345678", result.getTelephone());
        assertEquals(200, result.getCredit());
        assertTrue(result.isAdmin());
    }

    @Test
    void testUpdateCredit() {
        // Arrange
        String pseudo = "coach_titi";
        int nouveauCredit = 500;
        // Act
        utilisateurDAO.updateCredit(pseudo, nouveauCredit);
        // Assert
        Utilisateur result = utilisateurDAO.findById(pseudo);
        assertNotNull(result);
        assertEquals(nouveauCredit, result.getCredit());
    }

    @Test
    void testUpdatePassword() {
        // Arrange
        String pseudo = "coach_titi";
        String nouveauMotDePasse = "nouveauPassword123";
        // Act
        utilisateurDAO.updatePassword(pseudo, nouveauMotDePasse);
        // Assert
        Utilisateur result = utilisateurDAO.findById(pseudo);
        assertNotNull(result);
        assertEquals(nouveauMotDePasse, result.getMotDePasse());
    }
}
