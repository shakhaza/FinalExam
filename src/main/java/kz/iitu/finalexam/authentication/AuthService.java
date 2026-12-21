package kz.iitu.finalexam.authentication;

import kz.iitu.finalexam.DataBase.DataBaseConnection;
import kz.iitu.finalexam.model.Account;
import kz.iitu.finalexam.repository.UserRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Locale;

public class AuthService {

    private UserRepository users;
    private PasswordService passwords;
    private SupabaseAuth otp;

    public AuthService() {
        users = new UserRepository();
        passwords = new PasswordService();
        otp = new SupabaseAuth();
    }

    // Registration
    public Challenge register(String name, String email, String password) throws SQLException, IOException, InterruptedException {

        email = email.trim().toLowerCase(Locale.ROOT);

        if (name.isBlank() || email.isBlank() || password.isEmpty())
            throw new IllegalArgumentException("Fill in all fields!");


        if (password.length() < 8)
            throw new IllegalArgumentException("Password must contain at least 8 characters!");


        if (password.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("Password is too long!");

        Account account = users.account(email);

        if (account != null)
            throw new IllegalArgumentException("Account already exists!");


        String hash = passwords.hashPassword(password);
        otp.sendRegistrationOtp(email);

        return new Challenge(email, name.trim(), hash, null);
    }

    // Login
    public LoginAttempt login(String email, String password)
            throws SQLException, IOException, InterruptedException {

        email = email.trim().toLowerCase(Locale.ROOT);

        if (email.isEmpty() || password.isEmpty())
            return null;

        try (Connection connection = DataBaseConnection.getConnection()) {

            Account account = users.account(connection, email);

            if (account != null) {

                if (password.getBytes(StandardCharsets.UTF_8).length > 72)
                    return null;

                boolean correctPassword = passwords.checkPassword(
                        password, account.getHash()
                );

                if (!correctPassword)
                    return null;

                UserSession user = new UserSession(account.getId(), account.getName(), email, null);
                LoginAttempt attempt = new LoginAttempt(user, null);
                TrustedDevice device = new TrustedDevice();

                if (user.getUserId() != null && device.isTrusted(connection, user))
                    attempt.trusted = true;

                return attempt;
            }
        }

        return loginOldAccount(email, password);
    }

    // Send login verification code
    public Challenge beginLogin(LoginAttempt attempt) throws IOException, InterruptedException {

        UserSession user = attempt.user;

        if (user.getUserId() == null)
            otp.sendRegistrationOtp(user.getEmail());
        else
            otp.sendLoginOtp(user.getEmail());


        return new Challenge(user.getEmail(), user.getName(), attempt.migrationHash, user.getUserId());
    }


    // Verify OTP code
    public UserSession verify(Challenge challenge, String code) throws IOException, InterruptedException, SQLException {

        if (challenge.confirmed == null) {

            UserSession result = otp.verifyLoginOtp(challenge.email, code);

            if (!challenge.email.equalsIgnoreCase(result.getEmail()))
                throw new IOException("Email does not match!");


            if (challenge.expectedId != null) {

                if (!challenge.expectedId.equals(result.getUserId()))
                    throw new IOException("Account does not match!");

            }

            challenge.confirmed = new UserSession(result.getUserId(), challenge.name, challenge.email, result.getAccessToken());
        }

        // New account
        if (challenge.registration()) {
            users.insertVerified(challenge.confirmed, challenge.hash);

            // Old Supabase account
        } else if (challenge.hash != null) {

            users.migrateVerified(challenge.confirmed, challenge.hash);

            // Link existing account
        } else if (challenge.expectedId == null) {

            users.linkVerified(challenge.confirmed);
        }

        return challenge.confirmed;
    }

    // Login with old Supabase account
    private LoginAttempt loginOldAccount(String email, String password) throws IOException, InterruptedException {

        UserSession user = otp.login(email, password);
        if (user == null || user.getUserId() == null)
            return null;


        if (!email.equalsIgnoreCase(user.getEmail()))
            return null;


        if (password.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("Password is too long!");


        String hash = passwords.hashPassword(password);
        return new LoginAttempt(user, hash);
    }


    // Verification information
    public static class Challenge {

        private String email;
        private String name;
        private String hash;
        private String expectedId;
        private UserSession confirmed;

        private Challenge(String email, String name, String hash, String expectedId) {
            this.email = email;
            this.name = name;
            this.hash = hash;
            this.expectedId = expectedId;
        }

        public String email() {
            return email;
        }

        public boolean registration() {

            if (hash != null && expectedId == null) {
                return true;
            }

            return false;
        }
    }

    // Login information
    public static class LoginAttempt {

        private UserSession user;
        private String migrationHash;
        private boolean trusted;

        private LoginAttempt(UserSession user, String migrationHash) {
            this.user = user;
            this.migrationHash = migrationHash;
        }

        public UserSession trustedSession() {

            if (trusted)
                return user;

            return null;
        }
    }
}