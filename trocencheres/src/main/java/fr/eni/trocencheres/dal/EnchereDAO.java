package fr.eni.trocencheres.dal;

import java.util.List;

import fr.eni.trocencheres.bo.Enchere;

public interface EnchereDAO {
    void save(Enchere enchere);

    List<Enchere> findAll();

    List<Enchere> findByArticleAVendreId(long articleAVendreId);

    List<Enchere> findByAcquereurPseudo(String pseudo);

    void deleteByArticleAVendreId(long articleAVendreId);

    void deleteByAquereurPseudo(String pseudo);
}
