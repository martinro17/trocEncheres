package fr.eni.trocencheres.dal.exception;

public class EnchereDAOException extends RuntimeException {

    public EnchereDAOException(String message) {
        super(message);
    }

    public EnchereDAOException(String message, Throwable cause) {
        super(message, cause);
    }
}
