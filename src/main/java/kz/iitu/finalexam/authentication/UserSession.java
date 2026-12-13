package kz.iitu.finalexam.authentication;

public class UserSession {

    private String userId;
    private String name;
    private String email;
    private String accessToken;

    public UserSession(String userId, String name, String email, String accessToken) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.accessToken = accessToken;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getAccessToken() {
        return accessToken;
    }

    
}
