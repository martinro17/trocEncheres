package fr.eni.trocencheres.dal;

import java.util.List;

public interface AdresseDAO {
    void save(Adresse adresse);
    Adresse findById(long id);
    List<Adresse> findAll();
    void deleteById(long id);
}
