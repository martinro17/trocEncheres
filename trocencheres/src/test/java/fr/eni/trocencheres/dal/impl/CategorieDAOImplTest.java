package fr.eni.trocencheres.dal.impl;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import fr.eni.trocencheres.bo.Categorie;
import fr.eni.trocencheres.dal.CategorieDAO;
import fr.eni.trocencheres.dal.exception.CategorieDAOException;

@SpringBootTest
@Transactional
class CategorieDAOImplTest {

    @Autowired
    private CategorieDAO categorieDAO;

    @Test
    void testFindAll() {
        // Act
        List<Categorie> categories = categorieDAO.findAll();
        // Assert
        assertNotNull(categories);
    }

    @Test
    void testFindById() {
        // Arrange
        long categorieId = 1L;
        // Act
        Categorie categorie = categorieDAO.findById(categorieId);
        // Assert
        assertNotNull(categorie);
        assertEquals(categorieId, categorie.getId());
    }

    @Test
    void testFindByLibelle() {
        // Arrange
        String libelle = "Informatique";
        // Act
        Categorie categorie = categorieDAO.findByLibelle(libelle);
        // Assert
        assertNotNull(categorie);
        assertEquals(libelle, categorie.getLibelle());
    }

    @Test
    void testSave() {
        // Arrange
        Categorie categorie = new Categorie();
        categorie.setLibelle("Categorie test");
        // Act
        categorieDAO.save(categorie);
        // Assert
        assertTrue(categorie.getId() > 0);
        Categorie result = categorieDAO.findById(categorie.getId());
        assertNotNull(result);
        assertEquals("Categorie test", result.getLibelle());
    }

    @Test
    void testDeleteById() {
        // Arrange
        Categorie categorie = new Categorie();
        categorie.setLibelle("Categorie a supprimer");
        categorieDAO.save(categorie);
        long categorieId = categorie.getId();
        // Act
        categorieDAO.deleteById(categorieId);
        // Assert
        assertThrows(CategorieDAOException.class, () -> categorieDAO.findById(categorieId));
    }

    @Test
    void testUpdate() {
        // Arrange
        long categorieId = 1L;
        Categorie categorie = categorieDAO.findById(categorieId);
        categorie.setLibelle("Categorie modifiée");
        // Act
        categorieDAO.update(categorie);
        // Assert
        Categorie result = categorieDAO.findById(categorieId);
        assertNotNull(result);
        assertEquals("Categorie modifiée", result.getLibelle());
    }
}
