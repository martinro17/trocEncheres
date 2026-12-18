package fr.eni.trocencheres.dal.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import fr.eni.trocencheres.bo.Categorie;
import fr.eni.trocencheres.dal.CategorieDAO;
import fr.eni.trocencheres.dal.exception.CategorieDAOException;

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
    private static final String UPDATE = """
            UPDATE CATEGORIES SET libelle = :libelle WHERE no_categorie = :noCategorie
            """;

    @Autowired
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public void deleteById(long id) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("noCategorie", id);
            jdbcTemplate.update(DELETE_BY_ID, namedParameters);
        } catch (DataAccessException e) {
            throw new CategorieDAOException("Erreur lors de la suppression de la catégorie " + id, e);
        }
    }

    @Override
    public List<Categorie> findAll() {
        try {
            return jdbcTemplate.query(FIND_ALL, new BeanPropertyRowMapper<>(Categorie.class));
        } catch (DataAccessException e) {
            throw new CategorieDAOException("Erreur lors de la récupération des catégories", e);
        }
    }

    @Override
    public Categorie findById(long id) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("noCategorie", id);
            return jdbcTemplate.queryForObject(FIND_BY_ID, namedParameters,
                    new BeanPropertyRowMapper<>(Categorie.class));
        } catch (DataAccessException e) {
            throw new CategorieDAOException("Erreur lors de la récupération de la catégorie " + id, e);
        }
    }

    @Override
    public Categorie findByLibelle(String libelle) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("libelle", libelle);
            return jdbcTemplate.queryForObject(FIND_BY_LIBELLE, namedParameters,
                    new BeanPropertyRowMapper<>(Categorie.class));
        } catch (EmptyResultDataAccessException e) {
            return null;
        } catch (DataAccessException e) {
            throw new CategorieDAOException(
                    "Erreur lors de la récupération de la catégorie " + libelle, e);
        }
    }

    @Override
    public void save(Categorie categorie) {
        try {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("libelle", categorie.getLibelle());
            jdbcTemplate.update(INSERT, namedParameters, keyHolder, new String[] { "no_categorie" });
            if (keyHolder.getKey() != null) {
                categorie.setId(keyHolder.getKey().longValue());
            }
        } catch (DataAccessException e) {
            throw new CategorieDAOException("Erreur lors de l'insertion de la catégorie", e);
        }
    }

    @Override
    public void update(Categorie categorie) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();

            namedParameters.addValue("noCategorie", categorie.getId());
            namedParameters.addValue("libelle", categorie.getLibelle());

            int rowsAffected = jdbcTemplate.update(UPDATE, namedParameters);

            if (rowsAffected == 0) {
                throw new CategorieDAOException(
                        "Aucune catégorie trouvée avec l'identifiant " + categorie.getId());
            }

        } catch (DataAccessException e) {
            throw new CategorieDAOException(
                    "Erreur lors de la modification de la catégorie " + categorie.getId(), e);
        }
    }

}
