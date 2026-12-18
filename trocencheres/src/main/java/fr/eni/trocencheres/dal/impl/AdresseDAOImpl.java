package fr.eni.trocencheres.dal.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import fr.eni.trocencheres.bo.Adresse;
import fr.eni.trocencheres.dal.AdresseDAO;
import fr.eni.trocencheres.dal.exception.AdresseDAOException;

@Repository
public class AdresseDAOImpl implements AdresseDAO {

    private static final String DELETE_BY_ID = "DELETE FROM ADRESSES WHERE no_adresse = :id";
    private static final String FIND_ALL = "SELECT no_adresse AS id, rue, code_postal, ville FROM ADRESSES";
    private static final String FIND_BY_ID = "SELECT no_adresse AS id, rue, code_postal, ville FROM ADRESSES WHERE no_adresse = :id";
    private static final String INSERT = "INSERT INTO ADRESSES(rue, code_postal, ville, adresse_eni) VALUES (:rue, :codePostal, :ville, 1)";
    private static final String UPDATE = "UPDATE ADRESSES SET rue = :rue, code_postal = :codePostal, ville = :ville WHERE no_adresse = :id";

    @Autowired
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public void deleteById(long id) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("id", id);
            jdbcTemplate.update(DELETE_BY_ID, namedParameters);
        } catch (DataAccessException e) {
            throw new AdresseDAOException("Erreur lors de la suppression de l'adresse " + id, e);
        }
    }

    @Override
    public List<Adresse> findAll() {
        try {
            return jdbcTemplate.query(FIND_ALL, new BeanPropertyRowMapper<>(Adresse.class));
        } catch (DataAccessException e) {
            throw new AdresseDAOException("Erreur lors de la récupération des adresses ", e);
        }
    }

    @Override
    public Adresse findById(long id) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("id", id);
            return jdbcTemplate.queryForObject(FIND_BY_ID, namedParameters, new BeanPropertyRowMapper<>(Adresse.class));
        } catch (DataAccessException e) {
            throw new AdresseDAOException("Erreur lors de la récupération de l'adresse " + id, e);
        }
    }

    @Override
    public void save(Adresse adresse) {
        try {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("rue", adresse.getRue());
            namedParameters.addValue("codePostal", adresse.getCodePostal());
            namedParameters.addValue("ville", adresse.getVille());
            jdbcTemplate.update(INSERT, namedParameters, keyHolder, new String[] { "no_adresse" });
            if (keyHolder.getKey() != null) {
                adresse.setId(keyHolder.getKey().longValue());
            }
        } catch (DataAccessException e) {
            throw new AdresseDAOException("Erreur lors de l'insertion de l'adresse ", e);
        }
    }

    @Override
    public void update(Adresse adresse) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();

            namedParameters.addValue("id", adresse.getId());
            namedParameters.addValue("rue", adresse.getRue());
            namedParameters.addValue("codePostal", adresse.getCodePostal());
            namedParameters.addValue("ville", adresse.getVille());

            int rowsAffected = jdbcTemplate.update(UPDATE, namedParameters);

            if (rowsAffected == 0) {
                throw new AdresseDAOException("Aucune adresse trouvée avec l'identifiant " + adresse.getId());
            }

        } catch (DataAccessException e) {
            throw new AdresseDAOException("Erreur lors de la modification de l'adresse " + adresse.getId(), e);
        }
    }
}
