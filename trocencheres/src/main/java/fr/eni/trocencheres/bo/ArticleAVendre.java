package fr.eni.trocencheres.bo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ArticleAVendre {
	    private long id;
	    private String nom;
	    private String description;
	    private LocalDate dateDebutEncheres;
	    private LocalDate dateFinEncheres;
	    private int statut;
	    private int prixInitial;
	    private int prixVente;
	    private Categorie categorie;
	    private Adresse retrait;
	    private Utilisateur vendeur;
	    private List<Enchere> encheres = new ArrayList<>();

	    public ArticleAVendre() {
	    }
	    
		public ArticleAVendre(long id, String nom, String description, LocalDate dateDebutEncheres,
				LocalDate dateFinEncheres, int statut, int prixInitial, int prixVente, Categorie categorie,
				Adresse retrait, Utilisateur vendeur, List<Enchere> encheres) {
				setId(id);
			  	setNom(nom);
			    setDescription(description);
			    setDateDebutEncheres(dateDebutEncheres);
			    setDateFinEncheres(dateFinEncheres);
			    setStatut(statut);
			    setPrixInitial(prixInitial);
			    setPrixVente(prixVente);
			    setCategorie(categorie);
			    setRetrait(retrait);
			    setVendeur(vendeur);
			    setEncheres(encheres);
		}	
	    
	    public ArticleAVendre(String nom, String description, LocalDate dateDebutEncheres,
				LocalDate dateFinEncheres, int statut, int prixInitial, int prixVente, Categorie categorie,
				Adresse retrait, Utilisateur vendeur, List<Enchere> encheres) {
	    		setNom(nom);
	    	    setDescription(description);
	    	    setDateDebutEncheres(dateDebutEncheres);
	    	    setDateFinEncheres(dateFinEncheres);
	    	    setStatut(statut);
	    	    setPrixInitial(prixInitial);
	    	    setPrixVente(prixVente);
	    	    setCategorie(categorie);
	    	    setRetrait(retrait);
	    	    setVendeur(vendeur);
	    	    setEncheres(encheres);
		}

	    public long getId() {
	        return id;
	    }

	    public void setId(long id) {
	        this.id = id;
	    }

	    public String getNom() {
	        return nom;
	    }

	    public void setNom(String nom) {
	    	if (nom == null || nom.trim().isEmpty()) {
	    		throw new IllegalArgumentException("Le nom de l'article est obligatoire.");
	    	}
	    	if (nom.trim().length() > 150) {
	    		throw new IllegalArgumentException("Le nom de l'article est trop long (150 caractères max).");	
	    	}
	    		this.nom = nom;
	    }

	    public String getDescription() {
	        return description;
	    }

	    public void setDescription(String description) {
	    	if (description == null || description.trim().isEmpty()) {
	    		throw new IllegalArgumentException("La description de l'article est obligatoire.");
	    	}
	    	if (description.trim().length() > 550) {
	    		throw new IllegalArgumentException("La description est trop longue (550 caractères max).");	
	    	}
	        this.description = description;
	    }

	    public LocalDate getDateDebutEncheres() {
	        return dateDebutEncheres;
	    }

	    public void setDateDebutEncheres(LocalDate dateDebutEncheres) {
	    	if (dateDebutEncheres != null && this.dateFinEncheres != null
	    			&& dateDebutEncheres.isAfter(this.dateFinEncheres)) {
	    		throw new IllegalArgumentException("La date de début ne peut pas être après la date de fin.");
	    	}
	        this.dateDebutEncheres = dateDebutEncheres;
	    }

	    public LocalDate getDateFinEncheres() {
	        return dateFinEncheres;
	    }

	    public void setDateFinEncheres(LocalDate dateFinEncheres) {
	    	if (dateFinEncheres != null && this.dateDebutEncheres != null
	    			&& dateFinEncheres.isBefore(this.dateDebutEncheres)) {
	    		throw new IllegalArgumentException("La date de fin ne peut pas être avant la date de début.");
	    	}
	        this.dateFinEncheres = dateFinEncheres;
	    }

	    public int getStatut() {
	        return statut;
	    }

	    public void setStatut(int statut) {
	        if (statut != 0 && statut != 1 && statut != 2 && statut != 3 && statut != 100) {
	            throw new IllegalArgumentException(
	                "Le statut doit être 0 (non commencée), 1 (en cours), 2 (clôturée), 3 (livrée) ou 100 (annulée).");
	        }
	        this.statut = statut;
	    }

	    public int getPrixInitial() {
	        return prixInitial;
	    }

	    public void setPrixInitial(int prixInitial) {
	    	if (prixInitial < 0) {
	    		throw new IllegalArgumentException("Le prix initial ne peut pas être négatif.");
	    	}
	        this.prixInitial = prixInitial;
	    }

	    public int getPrixVente() {
	        return prixVente;
	    }

	    public void setPrixVente(int prixVente) {
	    	if (prixVente <0) {
	    		throw new IllegalArgumentException("Le prix de vente ne peut pas être négatif.");
	    	}
	        this.prixVente = prixVente;
	    }

	    public Categorie getCategorie() {
	        return categorie;
	    }

	    public void setCategorie(Categorie categorie) {
	        this.categorie = categorie;
	    }

	    public Adresse getRetrait() {
	        return retrait;
	    }

	    public void setRetrait(Adresse retrait) {
	        this.retrait = retrait;
	    }

	    public Utilisateur getVendeur() {
	        return vendeur;
	    }

	    public void setVendeur(Utilisateur vendeur) {
	        this.vendeur = vendeur;
	    }

	    public List<Enchere> getEncheres() {
	        return encheres;
	    }

	    public void setEncheres(List<Enchere> encheres) {
	        this.encheres = (encheres != null) ? encheres : new ArrayList<>();
	    }

	    @Override
	    public String toString() {
	        return "ArticleAVendre[id=" + id + ", nom=" + nom + ", description=" + description + ", dateDebutEncheres=" + dateDebutEncheres + ", dateFinEncheres=" + dateFinEncheres + ", statut=" + statut + ", prixInitial=" + prixInitial + ", prixVente=" + prixVente + "]";
	    }

}
