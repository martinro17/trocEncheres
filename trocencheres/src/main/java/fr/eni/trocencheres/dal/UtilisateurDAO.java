package fr.eni.trocencheres.dal;

import java.util.List;

import fr.eni.trocencheres.bo.Utilisateur;

public interface UtilisateurDAO {
    void save(Utilisateur utilisateur);

    List<Utilisateur> findAll();

    Utilisateur findById(String pseudo);

    Utilisateur findByEmail(String email);

    boolean existsByPseudo(String pseudo);

    boolean existsByEmail(String email);

    void deleteById(String pseudo);

    void update(Utilisateur utilisateur);
}
