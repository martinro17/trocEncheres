package fr.eni.trocencheres.dal.impl;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import fr.eni.trocencheres.bo.Adresse;
import fr.eni.trocencheres.bo.ArticleAVendre;
import fr.eni.trocencheres.bo.Categorie;
import fr.eni.trocencheres.bo.Utilisateur;
import fr.eni.trocencheres.dal.ArticleAVendreDAO;
import fr.eni.trocencheres.dal.exception.ArticleAVendreDAOException;

@Repository
public class ArticleAVendreDAOImpl implements ArticleAVendreDAO {
    private static final String SELECT_ARTICLE = """
            SELECT
                a.no_article,
                a.nom_article,
                a.description,
                a.photo,
                a.date_debut_encheres,
                a.date_fin_encheres,
                a.statut_enchere,
                a.prix_initial,
                a.prix_vente,
                u.pseudo,
                u.nom,
                u.prenom,
                u.email,
                u.telephone,
                u.credit,
                u.administrateur,
                c.no_categorie,
                c.libelle,
                ad.no_adresse,
                ad.rue,
                ad.code_postal,
                ad.ville
            FROM ARTICLES_A_VENDRE a
            INNER JOIN UTILISATEURS u ON a.id_utilisateur = u.pseudo
            INNER JOIN CATEGORIES c ON a.no_categorie = c.no_categorie
            INNER JOIN ADRESSES ad ON a.no_adresse_retrait = ad.no_adresse
            """;
    private static final String FIND_BY_ID = SELECT_ARTICLE + " WHERE a.no_article = :id";
    private static final String FIND_ALL = SELECT_ARTICLE;
    private static final String FIND_BY_CATEGORY_ID = SELECT_ARTICLE + " WHERE a.no_categorie = :categorieId";
    private static final String FIND_BY_VENDEUR_PSEUDO = SELECT_ARTICLE + " WHERE a.id_utilisateur = :pseudo";
    private static final String INSERT = """
            INSERT INTO ARTICLES_A_VENDRE (
                nom_article,
                description,
                photo,
                date_debut_encheres,
                date_fin_encheres,
                statut_enchere,
                prix_initial,
                prix_vente,
                id_utilisateur,
                no_categorie,
                no_adresse_retrait)
            VALUES (
                :nomArticle,
                :description,
                :photo,
                :dateDebutEncheres,
                :dateFinEncheres,
                :statutEnchere,
                :prixInitial,
                :prixVente,
                :idUtilisateur,
                :noCategorie,
                :noAdresseRetrait)
            """;
    private static final String DELETE_BY_ID = "DELETE FROM ARTICLES_A_VENDRE WHERE no_article = :id";
    private static final String UPDATE = """
            UPDATE ARTICLES_A_VENDRE
            SET
                nom_article = :nomArticle,
                description = :description,
                photo = :photo,
                date_debut_encheres = :dateDebutEncheres,
                date_fin_encheres = :dateFinEncheres,
                statut_enchere = :statutEnchere,
                prix_initial = :prixInitial,
                prix_vente = :prixVente,
                id_utilisateur = :idUtilisateur,
                no_categorie = :noCategorie,
                no_adresse_retrait = :noAdresseRetrait
            WHERE no_article = :id
            """;
    private static final String UPDATE_PHOTO = "UPDATE ARTICLES_A_VENDRE SET photo = :photo WHERE no_article = :id";

    @Autowired
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public void deleteById(long id) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("id", id);
            jdbcTemplate.update(DELETE_BY_ID, namedParameters);
        } catch (DataAccessException e) {
            throw new ArticleAVendreDAOException("Erreur lors de la suppression de l'article " + id, e);
        }
    }

    @Override
    public List<ArticleAVendre> findAll() {
        try {
            return jdbcTemplate.query(FIND_ALL, new ArticleRowMapper());
        } catch (DataAccessException e) {
            throw new ArticleAVendreDAOException("Erreur lors de la récupération des articles", e);
        }
    }

    @Override
    public List<ArticleAVendre> findByCategorieId(long categorieId) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("categorieId", categorieId);
            return jdbcTemplate.query(FIND_BY_CATEGORY_ID, namedParameters, new ArticleRowMapper());
        } catch (DataAccessException e) {
            throw new ArticleAVendreDAOException(
                    "Erreur lors de la récupération des articles de la catégorie " + categorieId, e);
        }
    }

    @Override
    public ArticleAVendre findById(long id) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("id", id);
            return jdbcTemplate.queryForObject(FIND_BY_ID, namedParameters, new ArticleRowMapper());
        } catch (DataAccessException e) {
            throw new ArticleAVendreDAOException("Erreur lors de la récupération de l'article " + id, e);
        }
    }

    @Override
    public List<ArticleAVendre> findByVendeurPseudo(String pseudo) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("pseudo", pseudo);
            return jdbcTemplate.query(FIND_BY_VENDEUR_PSEUDO, namedParameters, new ArticleRowMapper());
        } catch (DataAccessException e) {
            throw new ArticleAVendreDAOException("Erreur lors de la récupération des articles du vendeur " + pseudo, e);
        }
    }

    @Override
    public void save(ArticleAVendre articleAVendre) {
        try {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("nomArticle", articleAVendre.getNom());
            namedParameters.addValue("description", articleAVendre.getDescription());
            namedParameters.addValue("photo", null);
            namedParameters.addValue("dateDebutEncheres", articleAVendre.getDateDebutEncheres());
            namedParameters.addValue("dateFinEncheres", articleAVendre.getDateFinEncheres());
            namedParameters.addValue("statutEnchere", articleAVendre.getStatut());
            namedParameters.addValue("prixInitial", articleAVendre.getPrixInitial());
            // TODO: if prixVente can be null use this an modify BO from int to Integer
            // Integer prixVente = (Integer) rs.getObject("prix_vente");
            // articleAVendre.setPrixVente(prixVente);
            namedParameters.addValue("prixVente", articleAVendre.getPrixVente());
            namedParameters.addValue("idUtilisateur", articleAVendre.getVendeur().getPseudo());
            namedParameters.addValue("noCategorie", articleAVendre.getCategorie().getId());
            namedParameters.addValue("noAdresseRetrait", articleAVendre.getRetrait().getId());
            jdbcTemplate.update(INSERT, namedParameters, keyHolder, new String[] { "no_article" });
            if (keyHolder.getKey() != null) {
                articleAVendre.setId(keyHolder.getKey().longValue());
            }
        } catch (DataAccessException e) {
            throw new ArticleAVendreDAOException("Erreur lors de l'insertion de l'article", e);
        }
    }

    @Override
    public void update(ArticleAVendre articleAVendre) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();

            namedParameters.addValue("id", articleAVendre.getId());
            namedParameters.addValue("nomArticle", articleAVendre.getNom());
            namedParameters.addValue("description", articleAVendre.getDescription());
            namedParameters.addValue("photo", articleAVendre.getPhoto());
            namedParameters.addValue("dateDebutEncheres", articleAVendre.getDateDebutEncheres());
            namedParameters.addValue("dateFinEncheres", articleAVendre.getDateFinEncheres());
            namedParameters.addValue("statutEnchere", articleAVendre.getStatut());
            namedParameters.addValue("prixInitial", articleAVendre.getPrixInitial());
            namedParameters.addValue("prixVente", articleAVendre.getPrixVente());
            namedParameters.addValue("idUtilisateur", articleAVendre.getVendeur().getPseudo());
            namedParameters.addValue("noCategorie", articleAVendre.getCategorie().getId());
            namedParameters.addValue("noAdresseRetrait", articleAVendre.getRetrait().getId());

            int rowsAffected = jdbcTemplate.update(UPDATE, namedParameters);

            if (rowsAffected == 0) {
                throw new ArticleAVendreDAOException(
                        "Aucun article trouvé avec l'identifiant " + articleAVendre.getId());
            }

        } catch (DataAccessException e) {
            throw new ArticleAVendreDAOException(
                    "Erreur lors de la modification de l'article " + articleAVendre.getId(), e);
        }
    }

    @Override
    public void updatePhoto(long id, String photo) {
        try {
            MapSqlParameterSource namedParameters = new MapSqlParameterSource();
            namedParameters.addValue("id", id);
            namedParameters.addValue("photo", photo);
            int rowsAffected = jdbcTemplate.update(UPDATE_PHOTO, namedParameters);
            if (rowsAffected == 0) {
                throw new ArticleAVendreDAOException("Aucun article trouvé avec l'identifiant " + id);
            }
        } catch (DataAccessException e) {
            throw new ArticleAVendreDAOException(
                    "Erreur lors de la modification de la photo de l'article " + id, e);
        }
    }

    class ArticleRowMapper implements RowMapper<ArticleAVendre> {
        @Override
        public ArticleAVendre mapRow(ResultSet rs, int rowNum) throws SQLException {
            ArticleAVendre articleAVendre = new ArticleAVendre();
            articleAVendre.setId(rs.getLong("no_article"));
            articleAVendre.setNom(rs.getString("nom_article"));
            articleAVendre.setDescription(rs.getString("description"));
            articleAVendre.setPhoto(rs.getString("photo"));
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

            Utilisateur vendeur = new Utilisateur();
            vendeur.setPseudo(rs.getString("pseudo"));
            vendeur.setNom(rs.getString("nom"));
            vendeur.setPrenom(rs.getString("prenom"));
            vendeur.setEmail(rs.getString("email"));
            vendeur.setTelephone(rs.getString("telephone"));
            vendeur.setCredit(rs.getInt("credit"));
            vendeur.setAdmin(rs.getBoolean("administrateur"));
            articleAVendre.setVendeur(vendeur);

            Categorie categorie = new Categorie();
            categorie.setId(rs.getLong("no_categorie"));
            categorie.setLibelle(rs.getString("libelle"));
            articleAVendre.setCategorie(categorie);

            Adresse adresse = new Adresse();
            adresse.setId(rs.getLong("no_adresse"));
            adresse.setRue(rs.getString("rue"));
            adresse.setCodePostal(rs.getString("code_postal"));
            adresse.setVille(rs.getString("ville"));
            // TODO: adresse_eni pour prochaine iteration
            // adresse.setAdresseEni(rs.getBoolean("adresse_eni"));
            articleAVendre.setRetrait(adresse);
            articleAVendre.getVendeur().setAdresse(adresse);

            return articleAVendre;
        }
    }

}
