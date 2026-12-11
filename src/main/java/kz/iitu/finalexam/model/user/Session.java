package kz.iitu.finalexam.model.user;

import java.time.Instant;

/**
 * Сессия вошедшего пользователя: кто вошёл и когда.
 */
public class Session {

    private final User user;
    private final Instant loginTime;

    public Session(User user, Instant loginTime) {
        if (user == null || loginTime == null) {
            throw new IllegalArgumentException("У сессии должны быть пользователь и время входа");
        }
        this.user = user;
        this.loginTime = loginTime;
    }

    public User getUser() {
        return user;
    }

    public Instant getLoginTime() {
        return loginTime;
    }
}
