package fr.eni.trocencheres.dal.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import fr.eni.trocencheres.bo.Adresse;
import fr.eni.trocencheres.dal.AdresseDAO;

@Repository
public class AdresseDAOImpl implements AdresseDAO {

    private static final String DELETE_BY_ID = "DELETE FROM ADRESSES WHERE no_adresse = :id";
    private static final String FIND_ALL = "SELECT no_adresse AS id, rue, code_postal, ville FROM ADRESSES";
    private static final String FIND_BY_ID = "SELECT no_adresse AS id, rue, code_postal, ville FROM ADRESSES WHERE no_adresse = :id";
    private static final String INSERT = "INSERT INTO ADRESSES(rue, code_postal, ville, adresse_eni) VALUES (:rue, :codePostal, :ville, 1)";

    @Autowired
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public void deleteById(long id) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("id", id);
        jdbcTemplate.update(DELETE_BY_ID, namedParameters);
    }

    @Override
    public List<Adresse> findAll() {
        return jdbcTemplate.query(FIND_ALL, new BeanPropertyRowMapper<>(Adresse.class));
    }

    @Override
    public Adresse findById(long id) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("id", id);
        return jdbcTemplate.queryForObject(FIND_BY_ID, namedParameters, new BeanPropertyRowMapper<>(Adresse.class));
    }

    @Override
    public void save(Adresse adresse) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("rue", adresse.getRue());
        namedParameters.addValue("codePostal", adresse.getCodePostal());
        namedParameters.addValue("ville", adresse.getVille());
        jdbcTemplate.update(INSERT, namedParameters, keyHolder, new String[] { "no_adresse" });
        if (keyHolder.getKey() != null) {
            adresse.setId(keyHolder.getKey().longValue());
        }
    }
}
