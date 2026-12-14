package kz.iitu.finalexam.authentication;

import kz.iitu.finalexam.model.User;

// Хранит пользователя, который сейчас вошёл в приложение.
// Поле статическое: любой экран может узнать, кто вошёл, не передавая User через конструкторы.
public class Session {
    private static User currentUser;

    // Запоминаем пользователя после успешного входа
    public static void login(User user) {
        currentUser = user;
    }

    // Забываем пользователя (выход из аккаунта)
    public static void logout() {
        currentUser = null;
    }

    // Текущий пользователь или null, если никто не вошёл
    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}
