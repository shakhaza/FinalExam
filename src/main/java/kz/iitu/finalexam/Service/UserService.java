package kz.iitu.finalexam.Service;

import kz.iitu.finalexam.authentication.UserSession;
import kz.iitu.finalexam.repository.UserRepository;

import java.io.IOException;
import java.sql.SQLException;

public class UserService {
    private static final int MAX_NAME_LENGTH = 50;

    private UserRepository userRepository = new UserRepository();

    // Меняет имя пользователя (экран Settings) и возвращает имя, которое сохранилось в базе
    public String changeName(UserSession user, String newName) throws SQLException, IOException {
        if (user == null)
            throw new IllegalStateException("Please log in first");

        if (newName == null || newName.trim().isEmpty())
            throw new IllegalArgumentException("Name is required");

        String name = newName.trim();
        if (name.length() > MAX_NAME_LENGTH)
            throw new IllegalArgumentException("Name must be 50 characters or less");

        userRepository.updateName(user.getUserId(), name);
        return name;
    }

    public boolean addNewUser(String userName, String password, String fullName) {

        if (userName == null || userName.isEmpty())
            throw new IllegalArgumentException("User name is required");

        if (fullName == null || fullName.isEmpty())
            throw new IllegalArgumentException("Full name is required");

        if (password == null || password.isEmpty())
            throw new IllegalArgumentException("Password id required");

        if (password.length() < 6)
            throw new IllegalArgumentException("Password must be at least 6 character");


        return false;


    }
}
