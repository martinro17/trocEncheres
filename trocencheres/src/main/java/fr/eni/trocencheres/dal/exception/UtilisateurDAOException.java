package fr.eni.trocencheres.dal.exception;

public class UtilisateurDAOException extends RuntimeException {

    public UtilisateurDAOException(String message) {
        super(message);
    }

    public UtilisateurDAOException(String message, Throwable cause) {
        super(message, cause);
    }
}
