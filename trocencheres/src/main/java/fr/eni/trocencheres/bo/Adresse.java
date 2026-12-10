package fr.eni.trocencheres.bo;

import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class Adresse {
	  	private long id;
	  	
	  	@NotBlank(message = "La rue est obligatoire.")
	  	@Size(max = 150, message = "La rue est trop longue (150 caractères max).")
	  	private String rue;

	  	@Pattern(regexp = "^\\s*$|^\\s*[A-Za-z0-9\\s-]{2,12}\\s*$", message = "Le format du code postal est invalide.")
	  	private String codePostal;
	  	
	  	@NotBlank(message = "La ville est obligatoire.")
	  	@Size(max = 100, message = "La ville est trop longue (100 caractères max).")
	  	private String ville;
	    
	    public Adresse() {
	    }
	    
	    public Adresse(long id, String rue, String codePostal, String ville) {
	    	 setId(id);
	    	 setRue(rue);
	    	 setCodePostal(codePostal);
	    	 setVille(ville);
	    }
	    
		public Adresse(String rue, String codePostal, String ville) {
			 setRue(rue);
		     setCodePostal(codePostal);
			 setVille(ville);
		}

	    public long getId() {
	        return id;
	    }

	    public void setId(long id) {
	        this.id = id;
	    }

	    public String getRue() {
	        return rue;
	    }

	    public void setRue(String rue) {
	    	if (rue != null && rue.trim().length() >150) {
	    		throw new IllegalArgumentException("La rue est trop longue (150 caractères max).");
	    	}
	        this.rue = rue;
	    }

	    public String getCodePostal() {
	        return codePostal;
	    }

	    public void setCodePostal(String codePostal) {
	    	if (codePostal != null && !codePostal.isBlank() 
	    			&& !codePostal.trim().matches("[A-Za-z0-9\\s-]{2,12}")) {
	    		throw new IllegalArgumentException("Le format du code postal est invalide.");
	    	}
	        this.codePostal = codePostal;
	    }

	    public String getVille() {
	        return ville;
	    }

	    public void setVille(String ville) {
	    	if (ville != null && ville.trim().length() >100) {
	    		throw new IllegalArgumentException("La ville est trop longue (100 caractères max).");
	    	}
	        this.ville = ville;
	    }


	    @Override
	    public String toString() {
	        return "Adresse[id=" + id + ", rue=" + rue + ", codePostal=" + codePostal + ", ville=" + ville + "]";
	    }

	}

