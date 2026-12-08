package fr.eni.trocencheres.dal;

import java.util.List;

import fr.eni.trocencheres.bo.Enchere;

public interface EnchereDAO {
    void save(Enchere enchere);

    Enchere findById(long id);

    List<Enchere> findAll();

    List<Enchere> findByArticleAVendreId(long articleAVendreId);

    List<Enchere> findByAcquereurPseudo(String pseudo);

    void deleteById(long id);
}
