package kz.iitu.finalexam.authentication;

import kz.iitu.finalexam.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SessionTest {

    @AfterEach
    public void clearSession() {
        Session.logout();
    }

    @Test
    public void nobodyIsLoggedInAtStart() {
        assertNull(Session.getCurrentUser());
        assertFalse(Session.isLoggedIn());
    }

    @Test
    public void loginRemembersUser() {
        User user = new User(1, "Test User", "test@mail.kz", "hash");

        Session.login(user);

        assertTrue(Session.isLoggedIn());
        assertEquals(user, Session.getCurrentUser());
        assertEquals("test@mail.kz", Session.getCurrentUser().getEmail());
    }

    @Test
    public void logoutForgetsUser() {
        Session.login(new User(1, "Test User", "test@mail.kz", "hash"));

        Session.logout();

        assertNull(Session.getCurrentUser());
        assertFalse(Session.isLoggedIn());
    }
}
