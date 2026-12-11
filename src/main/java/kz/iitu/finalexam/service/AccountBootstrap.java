package kz.iitu.finalexam.service;

import kz.iitu.finalexam.model.user.HashedPassword;
import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.model.user.User;
import kz.iitu.finalexam.repository.TransactionRunner;
import kz.iitu.finalexam.repository.UserRepository;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

/**
 * Учётные записи при запуске (разделы 2.2 и 9 ТЗ):
 * если нет ни одного администратора — создаётся admin / admin123 и в журнал пишется
 * предупреждение сменить пароль; в совсем пустом хранилище ещё создаются демо-аккаунты barista и client.
 * Пароли хэшируются здесь, поэтому эти записи не могут лежать готовыми в файле или SQL.
 */
public class AccountBootstrap {

    public static final String ADMIN_LOGIN = "admin";
    public static final String ADMIN_PASSWORD = "admin123";
    public static final String DEMO_BARISTA_LOGIN = "barista";
    public static final String DEMO_BARISTA_PASSWORD = "barista123";
    public static final String DEMO_CLIENT_LOGIN = "client";
    public static final String DEMO_CLIENT_PASSWORD = "client123";

    private static final System.Logger LOG = System.getLogger(AccountBootstrap.class.getName());

    private final UserRepository users;
    private final TransactionRunner transactions;
    private final PasswordHasher passwordHasher;
    private final Clock clock;

    public AccountBootstrap(UserRepository users, TransactionRunner transactions,
                            PasswordHasher passwordHasher, Clock clock) {
        this.users = users;
        this.transactions = transactions;
        this.passwordHasher = passwordHasher;
        this.clock = clock;
    }

    /** Создать недостающие учётные записи. Возвращает логины созданных. */
    public List<String> run() {
        List<String> created = new ArrayList<>();
        transactions.runInTransaction(() -> {
            boolean emptyStorage = users.count() == 0;
            if (!users.existsByRole(Role.ADMIN)) {
                createDefaultAdmin(created);
            }
            if (emptyStorage) {
                createDemoAccounts(created);
            }
        });
        return created;
    }

    private void createDefaultAdmin(List<String> created) {
        if (users.existsByLogin(ADMIN_LOGIN)) {
            LOG.log(System.Logger.Level.ERROR, "В системе нет администратора, а логин «" + ADMIN_LOGIN
                    + "» занят другим пользователем — создайте администратора вручную");
            return;
        }
        users.save(User.newStaff("Администратор", ADMIN_LOGIN, hash(ADMIN_PASSWORD), Role.ADMIN, clock.instant()));
        created.add(ADMIN_LOGIN);
        LOG.log(System.Logger.Level.WARNING, "Создан администратор по умолчанию «" + ADMIN_LOGIN
                + "» с паролем «" + ADMIN_PASSWORD + "» — смените пароль!");
    }

    private void createDemoAccounts(List<String> created) {
        users.save(User.newStaff("Демо-бариста", DEMO_BARISTA_LOGIN, hash(DEMO_BARISTA_PASSWORD),
                Role.EMPLOYEE, clock.instant()));
        users.save(User.newCustomer("Демо-клиент", DEMO_CLIENT_LOGIN, hash(DEMO_CLIENT_PASSWORD), clock.instant()));
        created.add(DEMO_BARISTA_LOGIN);
        created.add(DEMO_CLIENT_LOGIN);
        LOG.log(System.Logger.Level.INFO, "Созданы демо-аккаунты «" + DEMO_BARISTA_LOGIN + "» и «"
                + DEMO_CLIENT_LOGIN + "»");
    }

    private HashedPassword hash(String password) {
        return passwordHasher.hash(password);
    }
}
