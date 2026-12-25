package kz.iitu.finalexam.Service;

import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

public class AvatarService {
    private Path file(String userId) {
        return Path.of(System.getProperty("user.home"), ".coffee-house", "avatars",
                UUID.fromString(userId) + ".avatar");
    }

    private byte[] read(Path path) throws IOException {
        if (Files.size(path) > 5 * 1024 * 1024)
            throw new IOException("File too large");
        return Files.readAllBytes(path);
    }

    private Image square(byte[] data) throws IOException {
        Image image = new Image(new ByteArrayInputStream(data), 512, 512, true, true);
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        int side = Math.min(width, height);
        if (image.isError() || image.getPixelReader() == null || side < 1)
            throw new IOException("Invalid image");
        return new WritableImage(image.getPixelReader(), (width - side) / 2,
                (height - side) / 2, side, side);
    }

    public Image load(String userId) {
        if (userId == null)
            return null;
        try {
            Path path = file(userId);
            if (Files.exists(path))
                return square(read(path));
        } catch (IOException | IllegalArgumentException ignored) {
            // Use the initial when the file is missing or damaged.
        }
        return null;
    }

    public Image save(String userId, Path source) throws IOException {
        byte[] data = read(source);
        Image image = square(data);
        Path target = file(userId);
        Files.createDirectories(target.getParent());
        Path temp = Files.createTempFile(target.getParent(), "photo-", ".tmp");
        try {
            Files.write(temp, data);
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
        return image;
    }

    public void remove(String userId) throws IOException {
        Files.deleteIfExists(file(userId));
    }
}
