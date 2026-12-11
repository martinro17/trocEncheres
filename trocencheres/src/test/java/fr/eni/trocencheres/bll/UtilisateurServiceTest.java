package fr.eni.trocencheres.bll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.eni.trocencheres.bo.Adresse;
import fr.eni.trocencheres.bo.Utilisateur;
import fr.eni.trocencheres.dal.AdresseDAO;
import fr.eni.trocencheres.dal.UtilisateurDAO;

class UtilisateurServiceTest {

    private UtilisateurDAO utilisateurDAO;
    private UtilisateurService service;

    // Avant chaque test : on crée un faux DAO et le service à tester
    @BeforeEach
    void preparer() {
        utilisateurDAO = mock(UtilisateurDAO.class);
        AdresseDAO adresseDAO = mock(AdresseDAO.class);
        service = new UtilisateurService(utilisateurDAO, adresseDAO);
    }

    // Un utilisateur correct, qu'on réutilise dans les tests
    private Utilisateur unUtilisateur() {
        return new Utilisateur("alice", "Martin", "Alice", "alice@mail.fr", "0601020304",
                "Motdepasse1!", 0, false, new Adresse("1 rue des Lilas", "44000", "Nantes"));
    }

    @Test
    void inscrire_offre10Points() {
        Utilisateur u = unUtilisateur();
        service.inscrire(u);
        assertEquals(10, u.getCredit());
    }

    @Test
    void inscrire_chiffreLeMotDePasse() {
        Utilisateur u = unUtilisateur();
        service.inscrire(u);
        assertNotEquals("Motdepasse1!", u.getMotDePasse());
    }

    @Test
    void inscrire_pseudoDejaUtilise_refuse() {
        when(utilisateurDAO.existsByPseudo("alice")).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.inscrire(unUtilisateur()));
    }

    @Test
    void inscrire_emailDejaUtilise_refuse() {
        when(utilisateurDAO.existsByEmail("alice@mail.fr")).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.inscrire(unUtilisateur()));
    }

    @Test
    void inscrire_motDePasseSansMajuscule_refuse() {
        Utilisateur u = unUtilisateur();
        u.setMotDePasse("motdepasse1!");
        assertThrows(BusinessException.class, () -> service.inscrire(u));
    }

    @Test
    void inscrire_motDePasseSansChiffre_refuse() {
        Utilisateur u = unUtilisateur();
        u.setMotDePasse("Motdepasse!!");
        assertThrows(BusinessException.class, () -> service.inscrire(u));
    }

    @Test
    void inscrire_motDePasseTropCourt_refuse() {
        Utilisateur u = unUtilisateur();
        u.setMotDePasse("Ab1!");
        assertThrows(BusinessException.class, () -> service.inscrire(u));
    }
}