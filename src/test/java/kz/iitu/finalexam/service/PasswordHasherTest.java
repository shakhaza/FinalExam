package kz.iitu.finalexam.service;

import kz.iitu.finalexam.model.user.HashedPassword;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {

    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    void correctPasswordMatches() {
        HashedPassword stored = hasher.hash("secret1");
        assertTrue(hasher.matches("secret1", stored));
    }

    @Test
    void wrongPasswordDoesNotMatch() {
        HashedPassword stored = hasher.hash("secret1");
        assertFalse(hasher.matches("secret2", stored));
        assertFalse(hasher.matches("Secret1", stored));
        assertFalse(hasher.matches("", stored));
        assertFalse(hasher.matches(null, stored));
    }

    @Test
    void samePasswordGetsDifferentSaltAndHash() {
        HashedPassword first = hasher.hash("secret1");
        HashedPassword second = hasher.hash("secret1");

        assertNotEquals(first.getSalt(), second.getSalt());
        assertNotEquals(first.getHash(), second.getHash());
    }

    @Test
    void saltIs16BytesAndKeyIs256Bits() {
        HashedPassword stored = hasher.hash("secret1");

        assertEquals(16, Base64.getDecoder().decode(stored.getSalt()).length);
        assertEquals(32, Base64.getDecoder().decode(stored.getHash()).length);
    }

    @Test
    void usesPbkdf2Sha256With65536Iterations() throws Exception {
        HashedPassword stored = hasher.hash("secret1");
        byte[] salt = Base64.getDecoder().decode(stored.getSalt());

        byte[] expected = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(new PBEKeySpec("secret1".toCharArray(), salt, 65_536, 256))
                .getEncoded();

        assertArrayEquals(expected, Base64.getDecoder().decode(stored.getHash()));
    }

    @Test
    void emptyPasswordIsNotHashed() {
        assertThrows(IllegalArgumentException.class, () -> hasher.hash(""));
    }
}
