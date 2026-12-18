package fr.eni.trocencheres.dal.exception;

public class CategorieDAOException extends RuntimeException {

    public CategorieDAOException(String message) {
        super(message);
    }

    public CategorieDAOException(String message, Throwable cause) {
        super(message, cause);
    }
}
