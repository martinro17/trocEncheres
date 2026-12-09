package fr.eni.trocencheres.bo;

import java.time.LocalDateTime;

public class Enchere {
	private LocalDateTime date;
    private int montant;
    private Utilisateur acquereur;
    private ArticleAVendre articleAVendre;

    public Enchere() {
    }
    
    public Enchere(LocalDateTime date, int montant, Utilisateur acquereur, ArticleAVendre articleAVendre) {
    	setDate(date);
        setMontant(montant);
        setAcquereur(acquereur);
        setArticleAVendre(articleAVendre);
	}

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
    	if (date == null) {
            throw new IllegalArgumentException("La date de l'enchère est obligatoire.");
        }
        this.date = date;
    }

    public int getMontant() {
        return montant;
    }

    public void setMontant(int montant) {
    	if (montant <= 0) {
    		throw new IllegalArgumentException("Le montant de l'enchère doit être supérieur à 0.");
    	}
        this.montant = montant;
    }

    public Utilisateur getAcquereur() {
        return acquereur;
    }

    public void setAcquereur(Utilisateur acquereur) {
    	 if (acquereur == null) {
    	        throw new IllegalArgumentException("L'acquéreur est obligatoire.");
    	    }
        this.acquereur = acquereur;
    }

    public ArticleAVendre getArticleAVendre() {
        return articleAVendre;
    }

    public void setArticleAVendre(ArticleAVendre articleAVendre) {
    	if (articleAVendre == null) {
            throw new IllegalArgumentException("L'article est obligatoire.");
        }
        this.articleAVendre = articleAVendre;
    }

    @Override
    public String toString() {
        return "Enchere[date=" + date + ", montant=" + montant + "]";
    }
}
