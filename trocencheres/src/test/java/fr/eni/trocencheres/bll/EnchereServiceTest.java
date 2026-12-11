package fr.eni.trocencheres.bll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.eni.trocencheres.bo.Adresse;
import fr.eni.trocencheres.bo.ArticleAVendre;
import fr.eni.trocencheres.bo.Enchere;
import fr.eni.trocencheres.bo.Utilisateur;
import fr.eni.trocencheres.dal.ArticleAVendreDAO;
import fr.eni.trocencheres.dal.EnchereDAO;
import fr.eni.trocencheres.dal.UtilisateurDAO;

class EnchereServiceTest {

    private ArticleAVendreDAO articleDAO;
    private UtilisateurDAO utilisateurDAO;
    private EnchereService service;
    private ArticleAVendre article;

    @BeforeEach
    void preparer() {
        EnchereDAO enchereDAO = mock(EnchereDAO.class);
        articleDAO = mock(ArticleAVendreDAO.class);
        utilisateurDAO = mock(UtilisateurDAO.class);
        service = new EnchereService(enchereDAO, articleDAO, utilisateurDAO);

        // Un article "en cours" avec un prix de départ de 10 points
        article = new ArticleAVendre();
        article.setId(1);
        article.setStatut(ArticleAVendreService.STATUT_EN_COURS);
        article.setPrixInitial(10);
        article.setPrixVente(10);
        article.setDateFinEncheres(LocalDate.now().plusDays(2));

        when(articleDAO.findById(1)).thenReturn(article);
    }

    private Utilisateur unUtilisateur(String pseudo, int credit) {
        return new Utilisateur(pseudo, "Nom", "Prenom", pseudo + "@mail.fr", null,
                "Motdepasse1!", credit, false, new Adresse("1 rue", "44000", "Nantes"));
    }

    @Test
    void encherir_offreValide_estAcceptee() {
        when(utilisateurDAO.findById("alice")).thenReturn(unUtilisateur("alice", 100));

        Enchere enchere = service.encherir(1, "alice", 11);

        assertEquals(11, enchere.getMontant());
    }

    @Test
    void encherir_offreTropBasse_refuse() {
        when(utilisateurDAO.findById("alice")).thenReturn(unUtilisateur("alice", 100));

        assertThrows(BusinessException.class, () -> service.encherir(1, "alice", 10));
    }

    @Test
    void encherir_creditInsuffisant_refuse() {
        when(utilisateurDAO.findById("alice")).thenReturn(unUtilisateur("alice", 5));

        assertThrows(BusinessException.class, () -> service.encherir(1, "alice", 11));
    }

    @Test
    void encherir_venteNonEnCours_refuse() {
        article.setStatut(ArticleAVendreService.STATUT_NON_COMMENCEE);

        assertThrows(BusinessException.class, () -> service.encherir(1, "alice", 11));
    }
}