package fr.eni.trocencheres.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class Categorie {
    private long id;
    @NotBlank(message = "Le libellé de la catégorie est obligatoire.")
    @Size(max = 100, message = "Le libellé est trop long (100 caractères max).")
    private String libelle;

    public Categorie() {
    }
    
	public Categorie(long id, String libelle) {
		setId(id);
	    setLibelle(libelle);
	}
	
    public Categorie(String libelle) {
    	setLibelle(libelle);
	}

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
    	if (libelle == null || libelle.trim().isEmpty()) {
    		throw new IllegalArgumentException("Le libellé de la catégorie est obligatoire.");
    	}
    	if (libelle.trim().length() > 100) {
    		throw new IllegalArgumentException("Le libellé est trop long (100 caractères max).");
    	}
        this.libelle = libelle;
    }

    @Override
    public String toString() {
        return "Categorie[id=" + id + ", libelle=" + libelle + "]";
    }

}

