package kz.iitu.finalexam.repository;

/**
 * Нарушение уникальности (например, логин уже занят).
 */
public class DuplicateKeyException extends DataAccessException {

    public DuplicateKeyException(String message, Throwable cause) {
        super(message, cause);
    }

    public DuplicateKeyException(String message) {
        super(message);
    }
}
