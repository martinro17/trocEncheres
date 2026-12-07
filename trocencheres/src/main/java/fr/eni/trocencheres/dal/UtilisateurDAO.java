package fr.eni.trocencheres.dal;

import java.util.List;

public interface UtilisateurDAO {
   void save(Utilisateur utilisateur);
   List<Utilisateur> findAll();
   Utilisateur findById(long id);
   Utilisateur findByPseudo(String pseudo);
   Utilisateur findByEmail(String email); 
   void deleteById(long id);
   boolean existsByPseudo(String pseudo);
   boolean existsByEmail(String email);
}