package fr.eni.trocEncheres.bo;

public class Adresse {
	  	private long id;
	    private String rue;
	    private String codePostal;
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

