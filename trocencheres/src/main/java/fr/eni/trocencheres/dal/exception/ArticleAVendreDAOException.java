package fr.eni.trocencheres.dal.exception;

public class ArticleAVendreDAOException extends RuntimeException {

    public ArticleAVendreDAOException(String message) {
        super(message);
    }

    public ArticleAVendreDAOException(String message, Throwable cause) {
        super(message, cause);
    }
}
