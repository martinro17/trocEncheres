package fr.eni.trocencheres.dal.impl;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import fr.eni.trocencheres.bo.ArticleAVendre;
import fr.eni.trocencheres.bo.Enchere;
import fr.eni.trocencheres.bo.Utilisateur;
import fr.eni.trocencheres.dal.EnchereDAO;

@SpringBootTest
@Transactional
class EnchereDAOImplTest {

    @Autowired
    private EnchereDAO enchereDAO;

    @Test
    void testFindAll() {
        List<Enchere> encheres = enchereDAO.findAll();
        assertNotNull(encheres);
    }

    @Test
    void testFindByAcquereurPseudo() {
        String pseudo = "coach_titi";
        List<Enchere> encheres = enchereDAO.findByAcquereurPseudo(pseudo);
        assertNotNull(encheres);
        for (Enchere enchere : encheres) {
            assertEquals(pseudo,
                    enchere.getAcquereur().getPseudo());
        }
    }

    @Test
    void testFindByArticleAVendreId() {
        long articleId = 4L;
        List<Enchere> encheres = enchereDAO.findByArticleAVendreId(articleId);
        assertNotNull(encheres);
        for (Enchere enchere : encheres) {
            assertEquals(articleId,
                    enchere.getArticleAVendre().getId());
        }
    }

    @Test
    void testSave() {
        // Arrange
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setPseudo("coach_toto");
        ArticleAVendre article = new ArticleAVendre();
        article.setId(1L);
        Enchere enchere = new Enchere();
        enchere.setAcquereur(utilisateur);
        enchere.setArticleAVendre(article);
        enchere.setMontant(150);
        enchere.setDate(LocalDateTime.now().withNano(0));
        // Act
        enchereDAO.save(enchere);
        // Assert
        List<Enchere> result = enchereDAO.findByArticleAVendreId(1L);
        assertTrue(result.stream().anyMatch(e -> e.getAcquereur().getPseudo().equals("coach_toto")
                && e.getMontant() == 150));
    }

    @Test
    void testDeleteByArticleAVendreId() {
        // Arrange
        long articleId = 1L;
        // Act
        enchereDAO.deleteByArticleAVendreId(articleId);
        // Assert
        List<Enchere> result = enchereDAO.findByArticleAVendreId(articleId);
        assertTrue(result.isEmpty());
    }
}
