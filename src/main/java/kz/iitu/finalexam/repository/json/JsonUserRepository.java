package kz.iitu.finalexam.repository.json;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.model.user.User;
import kz.iitu.finalexam.repository.DuplicateKeyException;
import kz.iitu.finalexam.repository.UserRepository;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Пользователи в файле users.json. Каждый метод заново читает файл, поэтому возвращает свежие объекты:
 * изменения попадают в файл только через {@link #save}. Методы synchronized — чтобы два потока
 * не записали файл одновременно.
 */
public class JsonUserRepository implements UserRepository {

    private final JsonFile file;

    public JsonUserRepository(Path dataDirectory) {
        this.file = new JsonFile(dataDirectory.resolve("users.json"));
    }

    @Override
    public synchronized Optional<User> findById(UUID id) {
        for (User user : readAll()) {
            if (user.getId().equals(id)) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    @Override
    public synchronized List<User> findAll() {
        return readAll();
    }

    /** Логин уникален без учёта регистра: занятый другим пользователем логин — {@link DuplicateKeyException}. */
    @Override
    public synchronized void save(User user) {
        List<User> users = readAll();
        boolean replaced = false;
        for (int i = 0; i < users.size(); i++) {
            User existing = users.get(i);
            if (existing.getId().equals(user.getId())) {
                users.set(i, user);
                replaced = true;
            } else if (existing.getLogin().equalsIgnoreCase(user.getLogin())) {
                throw new DuplicateKeyException("Логин уже занят: " + user.getLogin());
            }
        }
        if (!replaced) {
            users.add(user);
        }
        writeAll(users);
    }

    @Override
    public synchronized void deleteById(UUID id) {
        List<User> users = readAll();
        users.removeIf(user -> user.getId().equals(id));
        writeAll(users);
    }

    @Override
    public synchronized Optional<User> findByLogin(String login) {
        for (User user : readAll()) {
            if (user.getLogin().equalsIgnoreCase(login)) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    @Override
    public synchronized boolean existsByLogin(String login) {
        return findByLogin(login).isPresent();
    }

    @Override
    public synchronized List<User> findByRole(Role role) {
        List<User> result = new ArrayList<>();
        for (User user : readAll()) {
            if (user.getRole() == role) {
                result.add(user);
            }
        }
        return result;
    }

    @Override
    public synchronized boolean existsByRole(Role role) {
        return !findByRole(role).isEmpty();
    }

    @Override
    public synchronized long count() {
        return readAll().size();
    }

    private List<User> readAll() {
        List<User> users = new ArrayList<>();
        for (JsonElement record : file.read()) {
            users.add(UserJson.fromJson(record.getAsJsonObject()));
        }
        return users;
    }

    private void writeAll(List<User> users) {
        JsonArray records = new JsonArray();
        for (User user : users) {
            records.add(UserJson.toJson(user));
        }
        file.write(records);
    }
}
