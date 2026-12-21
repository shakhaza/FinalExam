package kz.iitu.finalexam.authentication;

import kz.iitu.finalexam.repository.UserRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;

public class TrustedDevice {

    private UserRepository repository;
    private Path folder;

    public TrustedDevice() {
        repository = new UserRepository();
        folder = Path.of(System.getProperty("user.home"), ".coffee-house");
    }

    // Remember device
    public void remember(UserSession session) throws IOException, SQLException {
        UUID id = UUID.fromString(session.getUserId());
        byte[] token = new byte[32];

        SecureRandom random = new SecureRandom();
        random.nextBytes(token);

        Files.createDirectories(folder);

        if (Files.getFileStore(folder).supportsFileAttributeView("posix"))
            Files.setPosixFilePermissions(folder, PosixFilePermissions.fromString("rwx------"));


        byte[] tokenHash = hash(token);

        repository.saveDevice(id, tokenHash);

        Path file = folder.resolve(id + ".device");

        Files.write(file, token);
    }


    // Check device
    public boolean isTrusted(Connection connection, UserSession session) {

        UUID id = UUID.fromString(session.getUserId());
        Path file = folder.resolve(id + ".device");

        try {

            if (!Files.isRegularFile(file))
                return false;

            if (Files.size(file) != 32)
                return false;

            byte[] token = Files.readAllBytes(file);

            byte[] tokenHash = hash(token);

            return repository.checkDevice(connection, id, tokenHash);

        } catch (IOException | SQLException e) {
            return false;
        }
    }

    // Hash token
    private byte[] hash(byte[] token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] tokenHash = digest.digest(token);
            return tokenHash;

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}