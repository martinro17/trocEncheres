package fr.eni.trocencheres.dal.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import fr.eni.trocencheres.bo.Categorie;
import fr.eni.trocencheres.dal.CategorieDAO;

@Repository
public class CategorieDAOImpl implements CategorieDAO {

    private static final String FIND_BY_ID = """
            SELECT no_categorie AS id, libelle FROM CATEGORIES WHERE no_categorie = :noCategorie
            """;
    private static final String FIND_ALL = """
            SELECT no_categorie AS id, libelle FROM CATEGORIES
            """;
    private static final String FIND_BY_LIBELLE = """
            SELECT no_categorie AS id, libelle FROM CATEGORIES WHERE libelle = :libelle
            """;
    private static final String INSERT = """
            INSERT INTO CATEGORIES (libelle) VALUES (:libelle)
            """;
    private static final String DELETE_BY_ID = """
            DELETE FROM CATEGORIES WHERE no_categorie = :noCategorie
            """;

    @Autowired
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public void deleteById(long id) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("noCategorie", id);
        jdbcTemplate.update(DELETE_BY_ID, namedParameters);
    }

    @Override
    public List<Categorie> findAll() {
        return jdbcTemplate.query(FIND_ALL, new BeanPropertyRowMapper<>(Categorie.class));
    }

    @Override
    public Categorie findById(long id) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("noCategorie", id);
        return jdbcTemplate.queryForObject(FIND_BY_ID, namedParameters, new BeanPropertyRowMapper<>(Categorie.class));
    }

    @Override
    public Categorie findByLibelle(String libelle) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("libelle", libelle);
        return jdbcTemplate.queryForObject(FIND_BY_LIBELLE, namedParameters,
                new BeanPropertyRowMapper<>(Categorie.class));
    }

    @Override
    public void save(Categorie categorie) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("libelle", categorie.getLibelle());
        jdbcTemplate.update(INSERT, namedParameters, keyHolder, new String[] { "no_categorie" });
        if (keyHolder.getKey() != null) {
            categorie.setId(keyHolder.getKey().longValue());
        }

    }

}
