package kz.iitu.finalexam.service;

import kz.iitu.finalexam.model.user.HashedPassword;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Хэширование паролей: PBKDF2WithHmacSHA256, 65 536 итераций, случайная соль 16 байт, ключ 256 бит
 * (раздел 2.4 ТЗ). Открытый пароль нигде не сохраняется — только хэш и соль.
 */
public class PasswordHasher {

    public static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    public static final int ITERATIONS = 65_536;
    public static final int SALT_BYTES = 16;
    public static final int KEY_BITS = 256;

    private final SecureRandom random = new SecureRandom();

    /** Хэш со свежей случайной солью: одинаковые пароли дают разные хэши. */
    public HashedPassword hash(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Пустой пароль нельзя хэшировать");
        }
        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);
        byte[] hash = derive(password, salt);
        return new HashedPassword(Base64.getEncoder().encodeToString(hash), Base64.getEncoder().encodeToString(salt));
    }

    /** Совпадает ли пароль с сохранённым хэшем. */
    public boolean matches(String password, HashedPassword stored) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        byte[] salt = Base64.getDecoder().decode(stored.getSalt());
        byte[] expected = Base64.getDecoder().decode(stored.getHash());
        byte[] actual = derive(password, salt);
        // Сравнение за постоянное время: по скорости ответа нельзя угадать, сколько байт совпало
        return MessageDigest.isEqual(expected, actual);
    }

    private static byte[] derive(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Алгоритм " + ALGORITHM + " недоступен", e);
        } finally {
            spec.clearPassword();
        }
    }
}
