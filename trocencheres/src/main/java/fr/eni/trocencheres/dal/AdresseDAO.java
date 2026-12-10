package fr.eni.trocencheres.dal;

import java.util.List;

import fr.eni.trocencheres.bo.Adresse;

public interface AdresseDAO {
    void save(Adresse adresse);

    Adresse findById(long id);

    List<Adresse> findAll();

    void deleteById(long id);

    void update(Adresse adresse);
}
