package fr.eni.trocencheres.dal.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import fr.eni.trocencheres.bo.Adresse;
import fr.eni.trocencheres.bo.Utilisateur;
import fr.eni.trocencheres.dal.UtilisateurDAO;
import fr.eni.trocencheres.dal.exception.UtilisateurDAOException;

@Repository
public class UtilisateurDAOImpl implements UtilisateurDAO {

    private static final String SELECT_UTILISATEUR = """
                SELECT
                    u.pseudo,
                    u.nom,
                    u.prenom,
                    u.email,
                    u.telephone,
                    u.mot_de_passe,
                    u.credit,
                    u.administrateur,
                    u.actif,
                    ad.no_adresse,
                    ad.rue,
                    ad.code_postal,
                    ad.ville
                FROM UTILISATEURS u
                INNER JOIN ADRESSES ad ON u.no_adresse = ad.no_adresse
            """;
    private static final String FIND_ALL = SELECT_UTILISATEUR;
    private static final String FIND_BY_ID = SELECT_UTILISATEUR + " WHERE pseudo = :pseudo";
    private static final String FIND_BY_EMAIL = SELECT_UTILISATEUR + " WHERE email = :email";
    private static final String INSERT = """
                INSERT INTO UTILISATEURS(
                    pseudo,
                    nom,
                    prenom,
                    email,
                    telephone,
                    mot_de_passe,
                    credit,
                    administrateur,
                    no_adresse)
                VALUES (
                    :pseudo,
                    :nom,
                    :prenom,
                    :email,
                    :telephone,
                    :motDePasse,
                    :credit,
                    :administrateur,
                    :noAdresse)
            """;
    private static final String DELETE_BY_ID = "DELETE FROM UTILISATEURS WHERE pseudo = :pseudo";
    private static final String EXISTS_BY_EMAIL = "SELECT COUNT(*) FROM UTILISATEURS WHERE email = :email";
    private static final String EXISTS_BY_PSEUDO = "SELECT COUNT(*) FROM UTILISATEURS WHERE pseudo = :pseudo";
    private static final String UPDATE = """
            UPDATE UTILISATEURS
            SET
                nom = :nom,
                prenom = :prenom,
                email = :email,
                telephone = :telephone,
                mot_de_passe = :motDePasse,
                credit = :credit,
                administrateur = :administrateur,
                no_adresse = :noAdresse
            WHERE pseudo = :pseudo
            """;
    private static final String UPDATE_CREDIT = """
            UPDATE UTILISATEURS
            SET credit = :credit
            WHERE pseudo = :pseudo
            """;
    private static final String UPDATE_PASSWORD = """
            UPDATE UTILISATEURS
            SET mot_de_passe = :motDePasse
            WHERE pseudo = :pseudo
            """;

    @Autowired
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public void deleteById(String pseudo) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("pseudo", pseudo);
            jdbcTemplate.update(DELETE_BY_ID, namedParameters);
        } catch (DataAccessException e) {
            throw new UtilisateurDAOException("Erreur lors de la suppression de l'utilisateur " + pseudo, e);
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("email", email);
            Integer count = jdbcTemplate.queryForObject(EXISTS_BY_EMAIL, namedParameters, Integer.class);
            return count != null && count > 0;
        } catch (DataAccessException e) {
            throw new UtilisateurDAOException("Erreur lors de la vérification de l'email " + email, e);
        }
    }

    @Override
    public boolean existsByPseudo(String pseudo) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("pseudo", pseudo);
            Integer count = jdbcTemplate.queryForObject(EXISTS_BY_PSEUDO, namedParameters, Integer.class);
            return count != null && count > 0;
        } catch (DataAccessException e) {
            throw new UtilisateurDAOException("Erreur lors de la vérification du pseudo " + pseudo, e);
        }
    }

    @Override
    public List<Utilisateur> findAll() {
        try {
            return jdbcTemplate.query(FIND_ALL, new UtilisateurRowMapper());
        } catch (DataAccessException e) {
            throw new UtilisateurDAOException("Erreur lors de la récupération des utilisateurs", e);
        }
    }

    @Override
    public Utilisateur findByEmail(String email) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("email", email);
            return jdbcTemplate.queryForObject(FIND_BY_EMAIL, namedParameters, new UtilisateurRowMapper());
        } catch (DataAccessException e) {
            throw new UtilisateurDAOException("Erreur lors de la recherche de l'utilisateur avec l'email " + email, e);
        }
    }

    @Override
    public Utilisateur findById(String pseudo) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("pseudo", pseudo);
            return jdbcTemplate.queryForObject(FIND_BY_ID, namedParameters, new UtilisateurRowMapper());
        } catch (DataAccessException e) {
            throw new UtilisateurDAOException("Erreur lors de la recherche de l'utilisateur " + pseudo, e);
        }
    }

    @Override
    public void save(Utilisateur utilisateur) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("pseudo", utilisateur.getPseudo());
            namedParameters.addValue("nom", utilisateur.getNom());
            namedParameters.addValue("prenom", utilisateur.getPrenom());
            namedParameters.addValue("email", utilisateur.getEmail());
            namedParameters.addValue("telephone", utilisateur.getTelephone());
            namedParameters.addValue("motDePasse", utilisateur.getMotDePasse());
            namedParameters.addValue("credit", utilisateur.getCredit());
            namedParameters.addValue("administrateur", utilisateur.isAdmin());
            namedParameters.addValue("noAdresse", utilisateur.getAdresse().getId());
            jdbcTemplate.update(INSERT, namedParameters);
        } catch (DataAccessException e) {
            throw new UtilisateurDAOException(
                    "Erreur lors de l'enregistrement de l'utilisateur " + utilisateur.getPseudo(), e);
        }
    }

    @Override
    public void update(Utilisateur utilisateur) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();

            namedParameters.addValue("pseudo", utilisateur.getPseudo());
            namedParameters.addValue("nom", utilisateur.getNom());
            namedParameters.addValue("prenom", utilisateur.getPrenom());
            namedParameters.addValue("email", utilisateur.getEmail());
            namedParameters.addValue("telephone", utilisateur.getTelephone());
            namedParameters.addValue("motDePasse", utilisateur.getMotDePasse());
            namedParameters.addValue("credit", utilisateur.getCredit());
            namedParameters.addValue("administrateur", utilisateur.isAdmin());
            namedParameters.addValue("noAdresse", utilisateur.getAdresse().getId());

            int rowsAffected = jdbcTemplate.update(UPDATE, namedParameters);

            if (rowsAffected == 0) {
                throw new UtilisateurDAOException(
                        "Aucun utilisateur trouvé avec le pseudo " + utilisateur.getPseudo());
            }

        } catch (DataAccessException e) {
            throw new UtilisateurDAOException(
                    "Erreur lors de la modification de l'utilisateur " + utilisateur.getPseudo(), e);
        }
    }

    @Override
    public void updateCredit(String pseudoVendeur, int credit) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("pseudo", pseudoVendeur);
            namedParameters.addValue("credit", credit);
            int rowsAffected = jdbcTemplate.update(UPDATE_CREDIT, namedParameters);
            if (rowsAffected == 0) {
                throw new UtilisateurDAOException(
                        "Aucun utilisateur trouvé avec le pseudo " + pseudoVendeur);
            }
        } catch (DataAccessException e) {
            throw new UtilisateurDAOException(
                    "Erreur lors de la modification du crédit de l'utilisateur " + pseudoVendeur, e);
        }
    }

    @Override
    public void updatePassword(String pseudoActuel, @Nullable String encode) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("pseudo", pseudoActuel);
            namedParameters.addValue("motDePasse", encode);
            int rowsAffected = jdbcTemplate.update(UPDATE_PASSWORD, namedParameters);
            if (rowsAffected == 0) {
                throw new UtilisateurDAOException(
                        "Aucun utilisateur trouvé avec le pseudo " + pseudoActuel);
            }
        } catch (DataAccessException e) {
            throw new UtilisateurDAOException(
                    "Erreur lors de la modification du mot de passe de l'utilisateur " + pseudoActuel, e);
        }
    }

    class UtilisateurRowMapper implements RowMapper<Utilisateur> {
        @Override
        public Utilisateur mapRow(ResultSet rs, int rowNum) throws SQLException {
            Utilisateur utilisateur = new Utilisateur();
            utilisateur.setPseudo(rs.getString("pseudo"));
            utilisateur.setNom(rs.getString("nom"));
            utilisateur.setPrenom(rs.getString("prenom"));
            utilisateur.setEmail(rs.getString("email"));
            utilisateur.setTelephone(rs.getString("telephone"));
            utilisateur.setMotDePasse(rs.getString("mot_de_passe"));
            utilisateur.setCredit(rs.getInt("credit"));
            utilisateur.setAdmin(rs.getBoolean("administrateur"));
            utilisateur.setActif(rs.getBoolean("actif"));

            Adresse adresse = new Adresse();
            adresse.setId(rs.getLong("no_adresse"));
            adresse.setRue(rs.getString("rue"));
            adresse.setCodePostal(rs.getString("code_postal"));
            adresse.setVille(rs.getString("ville"));
            // TODO: handle adresse_eni
            // adresse.setAdresseEni(rs.getBoolean("adresse_eni"));

            utilisateur.setAdresse(adresse);

            return utilisateur;
        }

    }

}
