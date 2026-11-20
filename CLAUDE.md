# Coffee House — ООП-проект на Java

Десктопное приложение кофейни: вход и регистрация (клиент / сотрудник / администратор), конструктор напитков, оплата и чек, очередь бариста, склад ингредиентов, симулятор «часа пик».
Цель проекта — показать чистое ООП, SOLID и паттерны GoF. Это не CRUD-магазин.

**Полное ТЗ:** `docs/spec.md`. Читай нужный раздел перед работой над модулем; не загружай весь файл без необходимости.

Дизайн: docs/design.md — обязателен для всех экранов UI; образцы в docs/design/.

## Стек и команды
- Java 21, Maven, JavaFX 21, JUnit 5
- Хранение: PostgreSQL через чистый JDBC (`PreparedStatement`, без ORM); Gson — только для экспорта отчётов симулятора в JSON
- Подключение к БД: `src/main/resources/db.properties` (в git не коммитится; шаблон — `db.properties.example`)
- Схема и демо-данные: `src/main/resources/db/schema.sql` и `seed.sql`, выполняются при первом запуске
- `mvnw test` — тесты (обязательно после каждого изменения в `model` или `service`)
- `mvnw clean compile` — сборка
- `mvnw javafx:run` — запуск приложения

## Пакеты (`kz.iitu.finalexam`)
Все пакеты ниже — подпакеты `kz.iitu.finalexam` (например, `kz.iitu.finalexam.model.user`).

| Пакет | Что внутри | Паттерн |
|---|---|---|
| `model.user` | `User`, `Role`, `Permission`, `CustomerProfile`, `InviteCode` | — |
| `model.beverage` | напитки и модификаторы | Decorator |
| `model.inventory` | `Ingredient`, `Inventory`, `LowStockEvent` | Observer |
| `model.order` | `Order`, `OrderItem`, состояния заказа | State |
| `model.pricing` | скидки | Strategy |
| `model.payment` | способы оплаты, `Receipt` | Strategy |
| `repository` | `Repository<T,ID>` + реализации на JDBC, `Database` (подключение, создание схемы) | Repository |
| `service` | `AuthService`, `OrderService`, `BaristaQueueManager`, `RushHourSimulator` и др. | Factory, Observer |
| `ui` | JavaFX-экраны, контроллеры, CSS | MVC |

## Правила
- В `model`, `repository`, `service` — **ни одного импорта `javafx.*`**. UI только вызывает сервисы и подписывается на события.
- Вместо цепочек `if-else`/`switch` по типам — полиморфизм и паттерны.
- Никаких `TODO`, заглушек и фиктивной логики в ядре.
- Пароли — только хэш PBKDF2 с солью, никогда открытым текстом.
- Права проверяются в сервисах (`AuthService.requirePermission(...)`), а не только скрытием кнопок в UI.
- Деньги — `BigDecimal`, не `double` (в БД — `NUMERIC(12,2)`).
- SQL — только через `PreparedStatement` с параметрами, никакой склейки строк; SQL живёт только в `repository`.
- Реальный пароль БД нигде не коммитится.
- Каждый новый класс ядра покрыт JUnit-тестами, включая граничные случаи.
- Перед крупным модулем — короткий план по файлам; не говори «готово», пока `mvn test` не зелёный.
- Код и имена — на английском, комментарии — на русском.
- Язык интерфейса — **русский**: все надписи, кнопки, подсказки, сообщения об ошибках и чеки. Название приложения в UI — «Coffee House».

## Референсы (только для идей, не копировать)
- https://github.com/Sothirich/CoffeeShopSystemManagement — роли и экраны на JavaFX
- https://github.com/himmat12/coffee_shop_pos — POS, MVC, добавки
- https://github.com/kulkarnishruti4/Coffee-Shop-Decorator-Service — Decorator для напитков
- https://github.com/leminhtrang99/coffee-shop-simulation — симуляция потока клиентов
