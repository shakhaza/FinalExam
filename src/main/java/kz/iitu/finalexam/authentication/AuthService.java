package kz.iitu.finalexam.authentication;

import kz.iitu.finalexam.model.User;
import kz.iitu.finalexam.repository.UserRepository;

import java.io.IOException;
import java.sql.SQLException;

public class AuthService {
    private UserRepository userRepository;
    private PasswordService passwordService;

    public AuthService(UserRepository userRepository, PasswordService passwordService) {
        this.userRepository = userRepository;
        this.passwordService = passwordService;
    }

    // Registration logic
    public boolean register(String fullName, String email, String password) throws SQLException, IOException {
        if (fullName == null || fullName.trim().isEmpty() ||
                email == null || email.trim().isEmpty() ||
                password == null || password.isEmpty()
        )
            return false;

        if (userRepository.emailExists(email))
            return false;

        String hashedPassword = passwordService.hashPassword(password);

        User user = new User(fullName, email, hashedPassword);

        return userRepository.saveUser(user);
    }


   // Login logic
    public User login(String email, String password) throws SQLException, IOException {
        if (email == null || password == null)
            return null;

        User user = userRepository.findByEmail(email);

        if (user == null)
            return null;

        boolean correctPassword = passwordService.checkPassword(password, user.getPassword());
        if (correctPassword)
            return user;


        return null;
    }

}
