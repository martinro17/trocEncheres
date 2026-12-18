package fr.eni.trocencheres.bll;

import java.time.LocalDate;
import java.util.UUID;
import java.util.function.Consumer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import fr.eni.trocencheres.bo.Adresse;
import fr.eni.trocencheres.bo.ArticleAVendre;
import fr.eni.trocencheres.bo.Categorie;
import fr.eni.trocencheres.bo.Utilisateur;
import fr.eni.trocencheres.dal.ArticleAVendreDAO;
import fr.eni.trocencheres.dal.CategorieDAO;
import fr.eni.trocencheres.dal.UtilisateurDAO;

@SpringBootTest
@Transactional
abstract class BllTestBase {

	protected static final String MOT_DE_PASSE = "Motdepasse1!";

	@Autowired
	protected UtilisateurService utilisateurService;
	@Autowired
	protected ArticleAVendreService articleService;
	@Autowired
	protected EnchereService enchereService;
	@Autowired
	protected CategorieService categorieService;
	@Autowired
	protected UtilisateurDAO utilisateurDAO;
	@Autowired
	protected ArticleAVendreDAO articleDAO;
	@Autowired
	protected CategorieDAO categorieDAO;

	// Inscrit un utilisateur (crédit initial = 10) et lui ajoute des points si
	// demandé.
	protected Utilisateur creerUtilisateur(String prefixe, int pointsEnPlus) {
		String pseudo = prefixe + UUID.randomUUID().toString().substring(0, 8);
		Utilisateur u = new Utilisateur();
		u.setPseudo(pseudo);
		u.setNom("Nom");
		u.setPrenom("Prenom");
		u.setEmail(pseudo + "@test.fr");
		u.setTelephone("0102030405");
		u.setMotDePasse(MOT_DE_PASSE);
		u.setAdresse(new Adresse("10 rue de test", "44000", "Nantes"));
		utilisateurService.inscrire(u);
		if (pointsEnPlus > 0) {
			utilisateurService.crediterSolde(pseudo, pointsEnPlus);
		}
		return utilisateurDAO.findById(pseudo);
	}

	protected Categorie creerCategorie() {
		String libelle = "Cat-" + UUID.randomUUID();
		categorieService.creer(new Categorie(libelle));
		return categorieDAO.findByLibelle(libelle);
	}

	// Met un article en vente (le statut dépend de la date de début).
	protected ArticleAVendre creerArticle(String nom, Utilisateur vendeur, Categorie categorie, LocalDate debut,
			LocalDate fin, int prixInitial) {
		ArticleAVendre a = new ArticleAVendre();
		a.setNom(nom);
		a.setDescription("Description de test");
		a.setPrixInitial(prixInitial);
		a.setCategorie(categorie);
		a.setVendeur(vendeur);
		a.setDateDebutEncheres(debut);
		a.setDateFinEncheres(fin);
		articleService.mettreEnVente(a);
		return a;
	}

	// Force un état directement en base (pour simuler le passage du temps).
	protected void forcer(long articleId, Consumer<ArticleAVendre> modification) {
		ArticleAVendre a = articleDAO.findById(articleId);
		modification.accept(a);
		articleDAO.update(a);
	}

	protected int credit(Utilisateur u) {
		return utilisateurDAO.findById(u.getPseudo()).getCredit();
	}
}