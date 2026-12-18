package fr.eni.trocencheres.dal.impl;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import fr.eni.trocencheres.bo.ArticleAVendre;
import fr.eni.trocencheres.bo.Enchere;
import fr.eni.trocencheres.bo.Utilisateur;
import fr.eni.trocencheres.dal.EnchereDAO;
import fr.eni.trocencheres.dal.exception.EnchereDAOException;

@Repository
public class EnchereDAOImpl implements EnchereDAO {

    private static final String SELECT_ENCHERE = """
            SELECT
                e.no_article,
                e.montant_enchere,
                e.date_enchere,
                u.pseudo,
                u.nom,
                u.prenom,
                u.email,
                u.telephone,
                u.credit,
                u.administrateur,
                a.nom_article,
                a.description,
                a.photo,
                a.date_debut_encheres,
                a.date_fin_encheres,
                a.statut_enchere,
                a.prix_initial,
                a.prix_vente
            FROM ENCHERES e
            INNER JOIN UTILISATEURS u ON e.id_utilisateur = u.pseudo
            INNER JOIN ARTICLES_A_VENDRE a ON e.no_article = a.no_article
            """;
    private static final String FIND_ALL = SELECT_ENCHERE;
    private static final String DELETE_BY_ARTICLE_ID = "DELETE FROM ENCHERES WHERE no_article = :noArticle";
    private static final String DELETE_BY_AQUEREUR_PSEUDO = "DELETE FROM ENCHERES WHERE id_utilisateur = :pseudo";
    private static final String FIND_BY_AQUEREUR_PSEUDO = SELECT_ENCHERE + "WHERE e.id_utilisateur = :pseudo";
    private static final String FIND_BY_ARTICLE_ID = SELECT_ENCHERE + "WHERE e.no_article = :noArticle";
    private static final String INSERT = """
            INSERT INTO ENCHERES (
                id_utilisateur,
                no_article,
                montant_enchere,
                date_enchere)
            VALUES (
                :pseudo,
                :noArticle,
                :montantEnchere,
                :dateEnchere)
            """;

    @Autowired
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public void deleteByArticleAVendreId(long articleAVendreId) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("noArticle", articleAVendreId);
            jdbcTemplate.update(DELETE_BY_ARTICLE_ID, namedParameters);
        } catch (DataAccessException e) {
            throw new EnchereDAOException("Erreur lors de la suppression des enchères de l'article " + articleAVendreId,
                    e);
        }
    }

    @Override
    public void deleteByAquereurPseudo(String pseudo) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("pseudo", pseudo);
            jdbcTemplate.update(DELETE_BY_AQUEREUR_PSEUDO, namedParameters);
        } catch (DataAccessException e) {
            throw new EnchereDAOException("Erreur lors de la suppression des enchères de l'acquéreur " + pseudo, e);
        }
    }

    @Override
    public List<Enchere> findAll() {
        try {
            return jdbcTemplate.query(FIND_ALL, new EnchereRowMapper());
        } catch (DataAccessException e) {
            throw new EnchereDAOException("Erreur lors de la récupération de toutes les enchères", e);
        }
    }

    @Override
    public List<Enchere> findByAcquereurPseudo(String pseudo) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("pseudo", pseudo);
            return jdbcTemplate.query(FIND_BY_AQUEREUR_PSEUDO, namedParameters, new EnchereRowMapper());
        } catch (DataAccessException e) {
            throw new EnchereDAOException("Erreur lors de la récupération des enchères de l'acquéreur " + pseudo, e);
        }
    }

    @Override
    public List<Enchere> findByArticleAVendreId(long articleAVendreId) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("noArticle", articleAVendreId);
            return jdbcTemplate.query(FIND_BY_ARTICLE_ID, namedParameters, new EnchereRowMapper());
        } catch (DataAccessException e) {
            throw new EnchereDAOException(
                    "Erreur lors de la récupération des enchères de l'article " + articleAVendreId, e);
        }
    }

    @Override
    public void save(Enchere enchere) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("pseudo", enchere.getAcquereur().getPseudo());
            namedParameters.addValue("noArticle", enchere.getArticleAVendre().getId());
            namedParameters.addValue("montantEnchere", enchere.getMontant());
            namedParameters.addValue("dateEnchere", enchere.getDate());
            jdbcTemplate.update(INSERT, namedParameters);
        } catch (DataAccessException e) {
            throw new EnchereDAOException("Erreur lors de l'enregistrement de l'enchère", e);
        }
    }

    class EnchereRowMapper implements RowMapper<Enchere> {
        @Override
        public Enchere mapRow(ResultSet rs, int rowNum) throws SQLException {
            Enchere enchere = new Enchere();

            Timestamp dateEnchere = rs.getTimestamp("date_enchere");
            if (dateEnchere != null) {
                enchere.setDate(dateEnchere.toLocalDateTime());
            }
            enchere.setMontant(rs.getInt("montant_enchere"));

            Utilisateur acquereur = new Utilisateur();
            acquereur.setPseudo(rs.getString("pseudo"));
            acquereur.setNom(rs.getString("nom"));
            acquereur.setPrenom(rs.getString("prenom"));
            acquereur.setEmail(rs.getString("email"));
            acquereur.setTelephone(rs.getString("telephone"));
            acquereur.setCredit(rs.getInt("credit"));
            acquereur.setAdmin(rs.getBoolean("administrateur"));
            enchere.setAcquereur(acquereur);

            ArticleAVendre articleAVendre = new ArticleAVendre();
            articleAVendre.setId(rs.getLong("no_article"));
            articleAVendre.setNom(rs.getString("nom_article"));
            articleAVendre.setDescription(rs.getString("description"));
            // TODO: handle photos
            // articleAVendre.setPhoto(rs.getString("photo"));
            Date dateDebut = rs.getDate("date_debut_encheres");
            if (dateDebut != null) {
                articleAVendre.setDateDebutEncheres(dateDebut.toLocalDate());
            }
            Date dateFin = rs.getDate("date_fin_encheres");
            if (dateFin != null) {
                articleAVendre.setDateFinEncheres(dateFin.toLocalDate());
            }
            articleAVendre.setStatut(rs.getInt("statut_enchere"));
            articleAVendre.setPrixInitial(rs.getInt("prix_initial"));
            articleAVendre.setPrixVente(rs.getInt("prix_vente"));
            enchere.setArticleAVendre(articleAVendre);

            return enchere;
        }
    }
}
