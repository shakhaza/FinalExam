package kz.iitu.finalexam.repository;

/**
 * Ошибка доступа к хранилищу (нет связи с БД, ошибка SQL и т.п.).
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    public DataAccessException(String message) {
        super(message);
    }
}
