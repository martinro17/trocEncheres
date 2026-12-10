package fr.eni.trocencheres.dal.impl;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import fr.eni.trocencheres.bo.Adresse;
import fr.eni.trocencheres.dal.AdresseDAO;
import fr.eni.trocencheres.dal.exception.AdresseDAOException;

@SpringBootTest
@Transactional
class AdresseDAOImplTest {

    @Autowired
    private AdresseDAO adresseDAO;

    @Test
    void testFindAll() {
        // Act
        List<Adresse> adresses = adresseDAO.findAll();
        // Assert
        assertNotNull(adresses);
    }

    @Test
    void testFindById() {
        // Arrange
        long adresseId = 1L;
        // Act
        Adresse adresse = adresseDAO.findById(adresseId);
        // Assert
        assertNotNull(adresse);
        assertEquals(adresseId, adresse.getId());
    }

    @Test
    void testSave() {
        // Arrange
        Adresse adresse = new Adresse();
        adresse.setRue("10 rue de test");
        adresse.setCodePostal("44000");
        adresse.setVille("Nantes");
        // Act
        adresseDAO.save(adresse);
        // Assert
        assertTrue(adresse.getId() > 0);
        Adresse result = adresseDAO.findById(adresse.getId());
        assertNotNull(result);
        assertEquals("10 rue de test", result.getRue());
        assertEquals("44000", result.getCodePostal());
        assertEquals("Nantes", result.getVille());
    }

    @Test
    void testDeleteById() {
        // Arrange
        Adresse adresse = new Adresse();
        adresse.setRue("20 rue a supprimer");
        adresse.setCodePostal("75000");
        adresse.setVille("Paris");
        adresseDAO.save(adresse);
        long adresseId = adresse.getId();
        // Act
        adresseDAO.deleteById(adresseId);
        // Assert
        assertThrows(AdresseDAOException.class, () -> adresseDAO.findById(adresseId));
    }

    @Test
    void testUpdate() {
        // Arrange
        long adresseId = 1L;
        Adresse adresse = adresseDAO.findById(adresseId);
        adresse.setRue("15 rue modifiée");
        adresse.setCodePostal("75000");
        adresse.setVille("Paris");
        // Act
        adresseDAO.update(adresse);
        // Assert
        Adresse result = adresseDAO.findById(adresseId);
        assertNotNull(result);
        assertEquals("15 rue modifiée", result.getRue());
        assertEquals("75000", result.getCodePostal());
        assertEquals("Paris", result.getVille());
    }
}
