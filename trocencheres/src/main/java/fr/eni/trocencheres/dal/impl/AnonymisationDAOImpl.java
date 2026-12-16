
package fr.eni.trocencheres.dal.impl;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import fr.eni.trocencheres.bo.Adresse;
import fr.eni.trocencheres.dal.AnonymisationDAO;
import fr.eni.trocencheres.dal.exception.AdresseDAOException;

@Repository
public class AnonymisationDAOImpl implements AnonymisationDAO {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public AnonymisationDAOImpl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String INSERT_ADRESSE_NEUTRE = """
            INSERT INTO ADRESSES (rue, code_postal, ville, adresse_eni)
            VALUES (:rue, :codePostal, :ville, 0)
            """;

	@Override
	public Adresse creerAdresseNeutre() {
	    try {
	        Adresse adresse = new Adresse(
	                "Adresse anonymisee",
	                "00000",
	                "Ville anonymisee"
	        );
	
	        KeyHolder keyHolder = new GeneratedKeyHolder();
	
	        MapSqlParameterSource params = new MapSqlParameterSource()
	                .addValue("rue", adresse.getRue())
	                .addValue("codePostal", adresse.getCodePostal())
	                .addValue("ville", adresse.getVille());
	
	        jdbcTemplate.update(
	                INSERT_ADRESSE_NEUTRE,
	                params,
	                keyHolder,
	                new String[] { "no_adresse" }
	        );
	
	        if (keyHolder.getKey() == null) {
	            throw new AdresseDAOException(
	                    "Impossible de récupérer l'identifiant de l'adresse neutre."
	            );
	        }
	
	        adresse.setId(keyHolder.getKey().longValue());
	
	        return adresse;
	
	    } catch (DataAccessException e) {
	        throw new AdresseDAOException(
	                "Erreur lors de la création de l'adresse neutre.", e
	        );
	    }
	}
}

