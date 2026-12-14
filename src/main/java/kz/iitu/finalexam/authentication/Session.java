package kz.iitu.finalexam.authentication;

// Хранит пользователя, который сейчас вошёл в приложение (UserSession из входа через Supabase).
// Поле статическое: любой экран может узнать, кто вошёл, не передавая пользователя через конструкторы.
public class Session {
    private static UserSession currentUser;

    // Запоминаем пользователя после успешного входа
    public static void login(UserSession user) {
        currentUser = user;
    }

    // Забываем пользователя (выход из аккаунта)
    public static void logout() {
        currentUser = null;
    }

    // Текущий пользователь или null, если никто не вошёл
    public static UserSession getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}
