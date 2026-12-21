package kz.iitu.finalexam.authentication;


public class Session {
    private static UserSession currentUser;


    public static void login(UserSession user) {
        currentUser = user;
    }


    public static void logout() {
        currentUser = null;
    }


    public static UserSession getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}
