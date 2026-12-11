package kz.iitu.finalexam.service;

/**
 * Вход не выполнен: неверный логин или пароль, учётная запись заблокирована и т.п.
 */
public class AuthenticationException extends RuntimeException {

    public AuthenticationException(String message) {
        super(message);
    }
}
