package kz.iitu.finalexam.service;

/**
 * Данные формы регистрации. Имя и логин очищаются от пробелов по краям, пароли — как ввёл пользователь.
 * Вместо null хранится пустая строка, чтобы проверки не падали.
 */
public class RegistrationForm {

    private final String fullName;
    private final String login;
    private final String password;
    private final String confirmPassword;

    public RegistrationForm(String fullName, String login, String password, String confirmPassword) {
        this.fullName = fullName == null ? "" : fullName.strip();
        this.login = login == null ? "" : login.strip();
        this.password = password == null ? "" : password;
        this.confirmPassword = confirmPassword == null ? "" : confirmPassword;
    }

    public String getFullName() {
        return fullName;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    /** Пароли в журналы не попадают. */
    @Override
    public String toString() {
        return "RegistrationForm[fullName=" + fullName + ", login=" + login + "]";
    }
}
