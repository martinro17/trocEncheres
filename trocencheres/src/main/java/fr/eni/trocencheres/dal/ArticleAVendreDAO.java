package fr.eni.trocencheres.dal;

import java.util.List;

import fr.eni.trocencheres.bo.ArticleAVendre;

public interface ArticleAVendreDAO {
    void save(ArticleAVendre articleAVendre);

    List<ArticleAVendre> findAll();

    List<ArticleAVendre> findByCategorieId(long categorieId);

    List<ArticleAVendre> findByVendeurPseudo(String pseudo);

    ArticleAVendre findById(long id);

    void deleteById(long id);

    void update(ArticleAVendre articleAVendre);

    void updatePhoto(long id, String photo);
}
