package fr.eni.trocencheres.dal.impl;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import fr.eni.trocencheres.bo.Adresse;
import fr.eni.trocencheres.bo.ArticleAVendre;
import fr.eni.trocencheres.bo.Categorie;
import fr.eni.trocencheres.bo.Utilisateur;
import fr.eni.trocencheres.dal.ArticleAVendreDAO;
import fr.eni.trocencheres.dal.exception.ArticleAVendreDAOException;

@SpringBootTest
@Transactional
class ArticleAVendreDAOImplTest {

    @Autowired
    private ArticleAVendreDAO articleAVendreDAO;

    @Test
    void testFindAll() {
        List<ArticleAVendre> articles = articleAVendreDAO.findAll();
        assertNotNull(articles);
    }

    @Test
    void testFindByCategorieId() {
        // Arrange
        long categorieId = 1L;
        // Act
        List<ArticleAVendre> articles = articleAVendreDAO.findByCategorieId(categorieId);
        // Assert
        assertNotNull(articles);
        for (ArticleAVendre article : articles) {
            assertEquals(categorieId, article.getCategorie().getId());
        }
    }

    @Test
    void testFindById() {
        // Arrange
        long articleId = 1L;
        // Act
        ArticleAVendre article = articleAVendreDAO.findById(articleId);
        // Assert
        assertNotNull(article);
        assertEquals(articleId, article.getId());
    }

    @Test
    void testFindByVendeurPseudo() {
        // Arrange
        String pseudo = "coach_titi";
        // Act
        List<ArticleAVendre> articles = articleAVendreDAO.findByVendeurPseudo(pseudo);
        // Assert
        assertNotNull(articles);
        for (ArticleAVendre article : articles) {
            assertEquals(pseudo, article.getVendeur().getPseudo());
        }
    }

    @Test
    void testSave() {
        // Arrange
        Utilisateur vendeur = new Utilisateur();
        vendeur.setPseudo("coach_titi");
        Categorie categorie = new Categorie();
        categorie.setId(1L);
        Adresse adresse = new Adresse();
        adresse.setId(1L);
        ArticleAVendre article = new ArticleAVendre();
        article.setNom("Test article");
        article.setDescription("Description du test");
        article.setDateDebutEncheres(LocalDate.now());
        article.setDateFinEncheres(LocalDate.now().plusDays(7));
        article.setStatut(1);
        article.setPrixInitial(100);
        article.setPrixVente(100);
        article.setVendeur(vendeur);
        article.setCategorie(categorie);
        article.setRetrait(adresse);
        // Act
        articleAVendreDAO.save(article);
        // Assert
        assertTrue(article.getId() > 0);
        ArticleAVendre result = articleAVendreDAO.findById(article.getId());
        assertNotNull(result);
        assertEquals("Test article", result.getNom());
        assertEquals("Description du test", result.getDescription());
        assertEquals(100, result.getPrixInitial());
        assertEquals("coach_titi", result.getVendeur().getPseudo());
        assertEquals(1L, result.getCategorie().getId());
    }

    @Test
    void testDeleteById() {
        // Arrange
        long articleId = 1L;
        // Act
        articleAVendreDAO.deleteById(articleId);
        // Assert
        assertThrows(ArticleAVendreDAOException.class, () -> articleAVendreDAO.findById(articleId));
    }

    @Test
    void testUpdate() {
        // Arrange
        long articleId = 1L;
        ArticleAVendre article = articleAVendreDAO.findById(articleId);
        article.setNom("Article modifié");
        article.setDescription("Nouvelle description");
        article.setDateFinEncheres(LocalDate.now().plusDays(14));
        article.setPrixInitial(200);
        article.setPrixVente(250);
        // Act
        articleAVendreDAO.update(article);
        // Assert
        ArticleAVendre result = articleAVendreDAO.findById(articleId);
        assertNotNull(result);
        assertEquals("Article modifié", result.getNom());
        assertEquals("Nouvelle description", result.getDescription());
        assertEquals(LocalDate.now().plusDays(14), result.getDateFinEncheres());
        assertEquals(200, result.getPrixInitial());
        assertEquals(250, result.getPrixVente());
    }
}
