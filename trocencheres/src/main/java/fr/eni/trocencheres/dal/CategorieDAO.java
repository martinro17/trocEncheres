package fr.eni.trocencheres.dal;

import java.util.List;

import fr.eni.trocencheres.bo.Categorie;

public interface CategorieDAO {
    void save(Categorie categorie);

    Categorie findById(long id);

    Categorie findByLibelle(String libelle);

    List<Categorie> findAll();

    void deleteById(long id);

    void update(Categorie categorie);
}
