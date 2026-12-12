package kz.iitu.finalexam.authentication;

import at.favre.lib.crypto.bcrypt.BCrypt;

public class PasswordService {

    public String hashPassword(String password){
        return BCrypt.withDefaults().hashToString(12,password.toCharArray());
    }

    public boolean checkPassword(String password, String hashedPassword) {
        return BCrypt.verifyer().verify(password.toCharArray(), hashedPassword).verified;
    }
}
