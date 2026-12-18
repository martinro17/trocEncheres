package fr.eni.trocencheres.dal.exception;

public class AdresseDAOException extends RuntimeException {

    public AdresseDAOException(String message) {
        super(message);
    }

    public AdresseDAOException(String message, Throwable cause) {
        super(message, cause);
    }
}
