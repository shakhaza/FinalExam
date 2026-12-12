# Отчёт по этапам (ветка logicbackendShakh)

Перед этапами отдельным коммитом убраны старые хвосты: `.gitignore` (не попадают в git `database.properties`,
`old-backend/`, `data/`, `.idea/dataSources.xml`), удалён старый `DashboardController` из корневого пакета,
в `Service/*.java` исправлен пакет `service` → `Service`.

## Этап 1. Текущий пользователь, кнопки «Басты бет» и Profile

### Что сделано
- После входа приложение запоминает, кто вошёл (класс `Session`).
- Кнопка Profile в боковом меню открывает экран с именем и email вошедшего пользователя.
- Кнопка «Басты бет» возвращает главный экран с меню товаров (корзина и выбранные товары сохраняются).
- Нажатая кнопка бокового меню подсвечивается существующим стилем `menu-button-active`.
- В проект добавлены тесты: в `pom.xml` подключён `maven-surefire-plugin` 3.2.5 (старый плагин из Maven 3.8.5
  не запускает JUnit 5).
- Log out и имя в шапке на этом этапе не делали.

### Файлы
Добавлены:
- `authentication/Session.java` — хранит вошедшего пользователя.
- `controller/ProfileController.java` — заполняет экран Profile.
- `resources/.../fxml/Profile.fxml` — разметка экрана Profile (только существующие CSS-классы).
- `src/test/java/.../authentication/SessionTest.java` — 3 теста.
- `docs/report.md` — этот отчёт.

Изменены:
- `controller/LoginController.java` — одна строка `Session.login(user)` после успешного входа.
- `controller/DashboardController.java` — поле `homeView`, методы `showHome`, `showProfile`, `loadView`, `showInCenter`.
- `resources/.../fxml/DashBoard.fxml` — у двух кнопок сайдбара добавлен только `onAction`
  (`#showHome` у «Басты бет», `#showProfile` у Profile), больше ничего не менялось.
- `pom.xml` — плагин surefire.

### Как это работает
1. Вход: `LoginController.onLogin()` → `AuthService.login(email, password)` → если пользователь найден и пароль
   верный, вызывается `Session.login(user)` и открывается `DashBoard.fxml`.
2. При загрузке главного экрана `DashboardController.initialize()` запоминает исходный центр `BorderPane`
   (меню товаров) в поле `homeView`.
3. Нажали Profile → `showProfile()` → `loadView("Profile.fxml")` загружает экран через `FXMLLoader` →
   `ProfileController.initialize()` берёт `Session.getCurrentUser()` и пишет имя и email в метки →
   `showInCenter()` ставит экран в центр `BorderPane` и переносит подсветку на кнопку Profile.
4. Нажали «Басты бет» → `showHome()` → `showInCenter(homeView, ...)` возвращает старый центр.
   Так как это тот же самый объект, корзина и поиск остаются как были.

### Как проверить вручную
1. `mvnw javafx:run`, войти существующим пользователем.
2. Нажать «☰ Menu», затем Profile → в центре экран Profile с вашим именем и email, кнопка Profile подсвечена.
3. Нажать «Басты бет» → вернулось меню товаров; если до этого что-то положили в корзину, оно там осталось.
4. Повторить Profile → «Басты бет» несколько раз — экраны меняются без ошибок.
5. `mvnw clean compile` и `mvnw test` — зелёные (3 теста).

### Сложные места для защиты
| Файл | Метод | Почему так |
|---|---|---|
| `Session.java` | `login` / `getCurrentUser` | Поле статическое, потому что пользователь один на всё приложение, и любой контроллер может его получить без передачи через конструкторы. |
| `DashboardController.java` | `initialize` | Исходный центр запоминаем сразу при загрузке, иначе после смены центра его уже не вернуть. |
| `DashboardController.java` | `showInCenter` | `BorderPane` берём через `sidebar.getParent()`, чтобы не добавлять `fx:id` корню чужого FXML. |
| `DashboardController.java` | `loadView` | Экран загружается заново при каждом нажатии, поэтому Profile всегда показывает актуального пользователя. |
| `ProfileController.java` | `initialize` | Если в `Session` никого нет, показываем «You are not logged in», а не падаем с `NullPointerException`. |
| `pom.xml` | surefire | Maven 3.8.5 по умолчанию берёт surefire 2.12, который не видит тесты JUnit 5. |
