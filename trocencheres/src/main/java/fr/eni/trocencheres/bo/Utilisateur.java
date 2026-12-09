package fr.eni.trocencheres.bo;



import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class Utilisateur {
	@NotBlank(message = "Le pseudo est obligatoire.")
	@Size(min = 2, max = 50, message = "Le pseudo doit contenir entre 2 et 50 caractères.")
	private String pseudo;

	@NotBlank(message = "Le nom est obligatoire.")
	@Size(max = 100, message = "Le nom est trop long (100 caractères max).")
	private String nom;

	@NotBlank(message = "Le prénom est obligatoire.")
	@Size(max = 100, message = "Le prénom est trop long (100 caractères max).")
	private String prenom;

	@NotBlank(message = "L'email est obligatoire.")
	@Size(max = 150, message = "L'email est trop long (150 caractères max).")
	@Pattern(regexp = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$", message = "L'adresse email est invalide.")
	private String email;

	@Pattern(regexp = "^$|^[+0-9][0-9\\s().-]{5,19}$", message = "Le numéro de téléphone est invalide.")
	private String telephone;

	@NotBlank(message = "Le mot de passe est obligatoire.")
	private String motDePasse;

	@Min(value = 0, message = "Le crédit ne peut pas être négatif.")
	@Max(value = 1_000_000_000, message = "Le crédit est trop élevé.")
	private int credit;

	@NotNull(message = "L'adresse est obligatoire.")
	private Adresse adresse;
	    private boolean admin;
	    

	    public Utilisateur() {
	    }
	    
		public Utilisateur(String pseudo, String nom, String prenom, String email, String telephone, String motDePasse,
				int credit, boolean admin, Adresse adresse) {
			setPseudo(pseudo);
		    setNom(nom);
		    setPrenom(prenom);
		    setEmail(email);
		    setTelephone(telephone);
		    setMotDePasse(motDePasse);
		    setCredit(credit);
		    setAdmin(admin);
		    setAdresse(adresse);
		}

	    public String getPseudo() {
	        return pseudo;
	    }

	    public void setPseudo(String pseudo) {
	    	if(pseudo == null || pseudo.trim().isEmpty()) {
	    		throw new IllegalArgumentException("Le pseudo est obligatoire.");
	    	}
	    	String val = pseudo.trim();
	    	if (val.length() < 2 || val.length() > 50) {
	    		throw new IllegalArgumentException("Le pseudo doit contenir entre 2 et 50 caractères.");
	    	}
	        this.pseudo = val;
	    }

	    public String getNom() {
	        return nom;
	    }

	    public void setNom(String nom) {
	     	if(nom == null || nom.trim().isEmpty()) {
	    		throw new IllegalArgumentException("Le nom est obligatoire.");
	    	}
	    	String val = nom.trim();
	    	if (val.length() < 1 || val.length() > 100) {
	    		throw new IllegalArgumentException("Le nom doit contenir entre 1 et 100 caractères.");
	    	}
	        this.nom = val;
	    }

	    public String getPrenom() {
	        return prenom;
	    }

	    public void setPrenom(String prenom) {
	    	if(prenom == null || prenom.trim().isEmpty()) {
	    		throw new IllegalArgumentException("Le prénom est obligatoire.");
	    	}
	    	String val = prenom.trim();
	    	if (val.length() < 1 || val.length() > 100) {
	    		throw new IllegalArgumentException("Le prénom doit contenir entre 1 et 100 caractères.");
	    	}
	        this.prenom = val;
	    }

	    public String getEmail() {
	        return email;
	    }

	    public void setEmail(String email) {
	    	if(email == null || email.trim().isEmpty()) {
	    		throw new IllegalArgumentException("L'email est obligatoire.");
	    	}
	    	String val = email.trim();
	    	if (val.length() > 150 || !val.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
	    		throw new IllegalArgumentException("L'adresse email est invalide.");
	    	}
	        this.email = val;
	    }

	    public String getTelephone() {
	        return telephone;
	    }

	    public void setTelephone(String telephone) {
	        if (telephone == null || telephone.trim().isEmpty()) {
	            this.telephone = null;
	            return;
	        }
	        String val = telephone.trim();
	        if (!val.matches("^[+0-9][0-9\\s().-]{5,19}$")) {
	            throw new IllegalArgumentException("Le numéro de téléphone est invalide (6 à 20 caractères, chiffres et symboles de téléphone uniquement).");
	        }
	        this.telephone = val;
	    }

	    public String getMotDePasse() {
	        return motDePasse;
	    }

	    public void setMotDePasse(String motDePasse) {
	        if (motDePasse == null || motDePasse.trim().isEmpty()) {
	            throw new IllegalArgumentException("Le mot de passe est obligatoire.");
	        }
	        this.motDePasse = motDePasse;
	    }

	    public int getCredit() {
	        return credit;
	    }

	    public void setCredit(int credit) {
	    	if (credit < 0 || credit > 1_000_000_000) {
	    		throw new IllegalArgumentException("Le crédit doit être compris entre 0 et 1 000 000 000.");
	    	}
	        this.credit = credit;
	    }

	    public boolean isAdmin() {
	        return admin;
	    }

	    public void setAdmin(boolean admin) {
	        this.admin = admin;
	    }

	    public Adresse getAdresse() {
	        return adresse;
	    }

	    public void setAdresse(Adresse adresse) {
	    	if (adresse == null) {
	    		throw new IllegalArgumentException("L'adresse est obligatoire.");
	    	}
	        this.adresse = adresse;
	    }

	    @Override
	    public String toString() {
	        return "Utilisateur[pseudo=" + pseudo + ", nom=" + nom + ", prenom=" + prenom + ", email=" + email + ", telephone=" + telephone + ", credit=" + credit + ", admin=" + admin + "]";
	    }
}
