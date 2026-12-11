package kz.iitu.finalexam.model.user;

/**
 * Хэш пароля и его соль (обе строки — Base64). Открытый пароль нигде не хранится.
 */
public class HashedPassword {

    private final String hash;
    private final String salt;

    public HashedPassword(String hash, String salt) {
        if (hash == null || hash.isBlank() || salt == null || salt.isBlank()) {
            throw new IllegalArgumentException("Хэш и соль пароля не могут быть пустыми");
        }
        this.hash = hash;
        this.salt = salt;
    }

    public String getHash() {
        return hash;
    }

    public String getSalt() {
        return salt;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof HashedPassword)) {
            return false;
        }
        HashedPassword that = (HashedPassword) other;
        return hash.equals(that.hash) && salt.equals(that.salt);
    }

    @Override
    public int hashCode() {
        return hash.hashCode();
    }

    /** Не выводим хэш в журналы и сообщения. */
    @Override
    public String toString() {
        return "HashedPassword[***]";
    }
}
