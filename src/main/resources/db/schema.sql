-- Схема Coffee House (PostgreSQL). Выполняется при каждом запуске, поэтому только IF NOT EXISTS.
-- Таблицы создаются в схеме из db.schema (search_path выставляет пул соединений).
-- В комментариях не используем точку с запятой: по ней скрипт делится на команды.

-- Пользователи. Поля профиля клиента и сотрудника лежат в одной строке, у чужого профиля они NULL.
CREATE TABLE IF NOT EXISTS users (
    id               UUID          PRIMARY KEY,
    full_name        VARCHAR(100)  NOT NULL,
    login            VARCHAR(20)   NOT NULL,
    password_hash    VARCHAR(100)  NOT NULL,
    password_salt    VARCHAR(100)  NOT NULL,
    role             VARCHAR(16)   NOT NULL CHECK (role IN ('CUSTOMER', 'EMPLOYEE', 'ADMIN')),
    active           BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMPTZ   NOT NULL,
    -- профиль клиента
    balance          NUMERIC(12, 2) CHECK (balance >= 0),
    bonus_points     INTEGER        CHECK (bonus_points >= 0),
    drinks_purchased INTEGER        CHECK (drinks_purchased >= 0),
    vip              BOOLEAN,
    -- профиль сотрудника и администратора
    staff_position   VARCHAR(16)    CHECK (staff_position IN ('BARISTA', 'CASHIER', 'MANAGER')),
    completed_orders INTEGER        CHECK (completed_orders >= 0),
    CONSTRAINT users_profile_matches_role CHECK (
        (role = 'CUSTOMER'
            AND balance IS NOT NULL AND bonus_points IS NOT NULL
            AND drinks_purchased IS NOT NULL AND vip IS NOT NULL
            AND staff_position IS NULL AND completed_orders IS NULL)
        OR
        (role <> 'CUSTOMER'
            AND balance IS NULL AND bonus_points IS NULL
            AND drinks_purchased IS NULL AND vip IS NULL
            AND staff_position IS NOT NULL AND completed_orders IS NOT NULL)
    )
);

-- Логин уникален без учёта регистра
CREATE UNIQUE INDEX IF NOT EXISTS users_login_lower_uq ON users (lower(login));
CREATE INDEX IF NOT EXISTS users_role_idx ON users (role);

-- Одноразовые коды приглашения для персонала
CREATE TABLE IF NOT EXISTS invite_codes (
    code        CHAR(8)      PRIMARY KEY,
    role        VARCHAR(16)  NOT NULL CHECK (role IN ('EMPLOYEE', 'ADMIN')),
    created_by  UUID         NOT NULL REFERENCES users (id),
    created_at  TIMESTAMPTZ  NOT NULL,
    expires_at  TIMESTAMPTZ  NOT NULL,
    used_by     UUID         REFERENCES users (id),
    used_at     TIMESTAMPTZ,
    CONSTRAINT invite_codes_expiry_after_creation CHECK (expires_at > created_at),
    CONSTRAINT invite_codes_usage_complete CHECK ((used_by IS NULL) = (used_at IS NULL))
);

-- Позиции меню: базовые напитки и добавки. position задаёт порядок показа (порядок добавления).
CREATE TABLE IF NOT EXISTS menu_items (
    code              VARCHAR(32)    PRIMARY KEY,
    position          SERIAL,
    type              VARCHAR(16)    NOT NULL CHECK (type IN ('DRINK', 'MILK', 'SYRUP', 'EXTRA_SHOT')),
    name              VARCHAR(100)   NOT NULL,
    price             NUMERIC(12, 2) NOT NULL CHECK (price >= 0),
    calories          INTEGER        NOT NULL CHECK (calories >= 0),
    prep_time_seconds INTEGER        NOT NULL CHECK (prep_time_seconds >= 0),
    available         BOOLEAN        NOT NULL DEFAULT TRUE,
    -- коды ингредиентов через запятую, без которых позицию нельзя заказать
    ingredients       VARCHAR(300)   NOT NULL
);

-- Остатки склада. Название и единица ингредиента берутся из кода (enum Ingredient).
CREATE TABLE IF NOT EXISTS inventory (
    ingredient VARCHAR(32) PRIMARY KEY,
    amount     INTEGER     NOT NULL CHECK (amount >= 0),
    threshold  INTEGER     NOT NULL CHECK (threshold >= 0)
);
