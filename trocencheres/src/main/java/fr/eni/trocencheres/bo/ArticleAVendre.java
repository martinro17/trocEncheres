package fr.eni.trocencheres.bo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ArticleAVendre {
	    private long id;
	    @NotBlank(message = "Le nom de l'article est obligatoire.")
	    @Size(max = 150, message = "Le nom est trop long (150 caractères max).")
	    private String nom;

	    @NotBlank(message = "La description est obligatoire.")
	    @Size(max = 550, message = "La description est trop longue (550 caractères max).")
	    private String description;

	    @NotNull(message = "La date de début des enchères est obligatoire.")
	    private LocalDate dateDebutEncheres;
	    
	    @NotNull(message = "La date de fin des enchères est obligatoire.")
	    private LocalDate dateFinEncheres;
	    
	    private int statut;

	    @Min(value = 0, message = "Le prix initial ne peut pas être négatif.")
	    private int prixInitial;

	    @Min(value = 0, message = "Le prix de vente ne peut pas être négatif.")
	    private int prixVente;
	    
	    @NotNull(message = "La catégorie est obligatoire.")
	    private Categorie categorie;
	    
	    @Valid
	    @NotNull(message = "L'adresse de retrait est obligatoire.")
	    private Adresse retrait;
	    
	    @NotNull(message = "Le vendeur est obligatoire.")
	    private Utilisateur vendeur;
	    
	    private List<Enchere> encheres = new ArrayList<>();
	    private String photo;

	    public ArticleAVendre() {
	    }
	    
		public ArticleAVendre(long id, String nom, String description, LocalDate dateDebutEncheres,
				LocalDate dateFinEncheres, int statut, int prixInitial, int prixVente, Categorie categorie,
				Adresse retrait, Utilisateur vendeur, List<Enchere> encheres, String photo) {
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
			    setPhoto(photo);
		}	
	    
	    public ArticleAVendre(String nom, String description, LocalDate dateDebutEncheres,
				LocalDate dateFinEncheres, int statut, int prixInitial, int prixVente, Categorie categorie,
				Adresse retrait, Utilisateur vendeur, List<Enchere> encheres, String photo) {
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
	    	    setPhoto(photo);
		}

	    public String getPhoto() {
			return photo;
		}

		public void setPhoto(String photo) {
			this.photo = photo;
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
	        this.dateDebutEncheres = dateDebutEncheres;
	    }

	    public LocalDate getDateFinEncheres() {
	        return dateFinEncheres;
	    }

	    public void setDateFinEncheres(LocalDate dateFinEncheres) {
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
	        return "ArticleAVendre[id=" + id + ", nom=" + nom + ", description=" + description + ", dateDebutEncheres=" + dateDebutEncheres + ", dateFinEncheres=" + dateFinEncheres + ", statut=" + statut + ", prixInitial=" + prixInitial + ", prixVente=" + prixVente + ", photo=" + photo + "]";
	    }

}
