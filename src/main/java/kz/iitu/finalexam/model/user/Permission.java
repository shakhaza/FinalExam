package kz.iitu.finalexam.model.user;

/**
 * Право на действие в системе. Набор прав каждой роли задаёт {@link Role}.
 */
public enum Permission {
    PLACE_ORDER("собирать и оплачивать заказы"),
    VIEW_OWN_ORDERS("видеть свои заказы и бонусы"),
    MANAGE_BARISTA_QUEUE("работать с очередью бариста"),
    VIEW_INVENTORY("смотреть остатки склада"),
    RESTOCK_INVENTORY("пополнять склад"),
    MANAGE_MENU("менять цены и доступность позиций меню"),
    CREATE_INVITE_CODES("создавать коды приглашения"),
    MANAGE_USERS("блокировать и разблокировать пользователей"),
    RUN_SIMULATION("запускать симулятор «час пик»"),
    VIEW_REPORTS("смотреть отчёты");

    private final String description;

    Permission(String description) {
        this.description = description;
    }

    /** Описание права для сообщений интерфейса (с маленькой буквы). */
    public String getDescription() {
        return description;
    }
}
