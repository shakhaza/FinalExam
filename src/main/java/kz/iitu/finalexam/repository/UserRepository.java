package kz.iitu.finalexam.repository;

import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.model.user.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Хранилище пользователей. Логин уникален и ищется без учёта регистра.
 * {@link #save} бросает {@link DuplicateKeyException}, если логин уже занят другим пользователем.
 */
public interface UserRepository extends Repository<User, UUID> {

    Optional<User> findByLogin(String login);

    boolean existsByLogin(String login);

    List<User> findByRole(Role role);

    boolean existsByRole(Role role);

    long count();
}
