package kz.iitu.finalexam.model.user;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import static kz.iitu.finalexam.model.user.Permission.CREATE_INVITE_CODES;
import static kz.iitu.finalexam.model.user.Permission.MANAGE_BARISTA_QUEUE;
import static kz.iitu.finalexam.model.user.Permission.MANAGE_MENU;
import static kz.iitu.finalexam.model.user.Permission.MANAGE_USERS;
import static kz.iitu.finalexam.model.user.Permission.PLACE_ORDER;
import static kz.iitu.finalexam.model.user.Permission.RESTOCK_INVENTORY;
import static kz.iitu.finalexam.model.user.Permission.RUN_SIMULATION;
import static kz.iitu.finalexam.model.user.Permission.VIEW_INVENTORY;
import static kz.iitu.finalexam.model.user.Permission.VIEW_OWN_ORDERS;
import static kz.iitu.finalexam.model.user.Permission.VIEW_REPORTS;

/**
 * Роль пользователя. Каждая роль хранит свой набор прав (раздел 1 ТЗ),
 * признак «клиент или персонал» и должность, которую получает новый сотрудник.
 */
public enum Role {

    CUSTOMER("Клиент", true, null,
            EnumSet.of(PLACE_ORDER, VIEW_OWN_ORDERS)),

    EMPLOYEE("Сотрудник", false, Position.BARISTA,
            EnumSet.of(PLACE_ORDER, MANAGE_BARISTA_QUEUE, VIEW_INVENTORY)),

    ADMIN("Администратор", false, Position.MANAGER,
            EnumSet.of(PLACE_ORDER, MANAGE_BARISTA_QUEUE, VIEW_INVENTORY, RESTOCK_INVENTORY, MANAGE_MENU,
                    CREATE_INVITE_CODES, MANAGE_USERS, RUN_SIMULATION, VIEW_REPORTS));

    private final String displayName;
    private final boolean customer;
    private final Position defaultPosition;
    private final Set<Permission> permissions;

    Role(String displayName, boolean customer, Position defaultPosition, EnumSet<Permission> permissions) {
        this.displayName = displayName;
        this.customer = customer;
        this.defaultPosition = defaultPosition;
        this.permissions = Collections.unmodifiableSet(permissions);
    }

    /** true — у пользователя профиль клиента (баланс, бонусы), false — профиль сотрудника. */
    public boolean isCustomer() {
        return customer;
    }

    /** Должность нового пользователя с этой ролью; у клиента должности нет (null). */
    public Position getDefaultPosition() {
        return defaultPosition;
    }

    /** Код приглашения выдаётся только на роли персонала. */
    public boolean isInvitable() {
        return !customer;
    }

    public boolean has(Permission permission) {
        return permissions.contains(permission);
    }

    public Set<Permission> getPermissions() {
        return permissions;
    }

    public String getDisplayName() {
        return displayName;
    }
}
