package kz.iitu.finalexam.service;

/**
 * У текущего пользователя нет права на действие (или никто не вошёл в систему).
 */
public class AccessDeniedException extends RuntimeException {

    public AccessDeniedException(String message) {
        super(message);
    }
}
