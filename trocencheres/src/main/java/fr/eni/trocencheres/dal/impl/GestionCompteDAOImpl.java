
package fr.eni.trocencheres.dal.impl;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import fr.eni.trocencheres.dal.GestionCompteDAO;

@Repository
public class GestionCompteDAOImpl implements GestionCompteDAO {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public GestionCompteDAOImpl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String UPDATE_STATUT = """
            UPDATE UTILISATEURS
            SET actif = :actif
            WHERE pseudo = :pseudo
            """;

    @Override
    public void modifierStatut(String pseudo, boolean actif) {

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("pseudo", pseudo)
                .addValue("actif", actif);

        int lignesModifiees = jdbcTemplate.update(UPDATE_STATUT, params);

        if (lignesModifiees == 0) {
            throw new IllegalArgumentException(
                    "Aucun utilisateur trouvé avec le pseudo : " + pseudo
            );
        }
    }
}
