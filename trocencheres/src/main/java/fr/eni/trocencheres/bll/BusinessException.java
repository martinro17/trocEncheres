package fr.eni.trocencheres.bll;

/**
 * Erreur "métier" : une règle de gestion n'est pas respectée.
 * Le message est écrit pour être compris par l'utilisateur.
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BusinessException(String message) {
        super(message);
    }
}
