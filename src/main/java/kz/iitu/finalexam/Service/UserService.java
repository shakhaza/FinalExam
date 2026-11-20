package kz.iitu.finalexam.Service;

public class UserService {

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
