package kz.iitu.finalexam.service;

import java.util.ArrayList;
import java.util.List;

/**
 * Правила раздела 2.3 ТЗ. Для каждого поля возвращается одна (первая нарушенная) ошибка.
 */
public class RegistrationValidator {

    public static final int FULL_NAME_MAX = 100;
    public static final int LOGIN_MIN = 3;
    public static final int LOGIN_MAX = 20;
    public static final int PASSWORD_MIN = 6;
    public static final int PASSWORD_MAX = 128;

    public List<ValidationError> validate(RegistrationForm form) {
        List<ValidationError> errors = new ArrayList<>();
        addIfProblem(errors, FormField.FULL_NAME, fullNameProblem(form.getFullName()));
        addIfProblem(errors, FormField.LOGIN, loginProblem(form.getLogin()));
        addIfProblem(errors, FormField.PASSWORD, passwordProblem(form.getPassword()));
        addIfProblem(errors, FormField.CONFIRM_PASSWORD,
                confirmationProblem(form.getPassword(), form.getConfirmPassword()));
        return errors;
    }

    /** Проверка пароля; поле передаётся, чтобы правило работало и для смены пароля. */
    public List<ValidationError> validatePassword(FormField field, String password) {
        List<ValidationError> errors = new ArrayList<>();
        addIfProblem(errors, field, passwordProblem(password == null ? "" : password));
        return errors;
    }

    private static void addIfProblem(List<ValidationError> errors, FormField field, String problem) {
        if (problem != null) {
            errors.add(new ValidationError(field, problem));
        }
    }

    private static String fullNameProblem(String fullName) {
        if (fullName.isEmpty()) {
            return "Введите имя";
        }
        if (fullName.length() > FULL_NAME_MAX) {
            return "Имя — не длиннее " + FULL_NAME_MAX + " символов";
        }
        return null;
    }

    private static String loginProblem(String login) {
        if (login.isEmpty()) {
            return "Введите логин";
        }
        if (login.length() < LOGIN_MIN || login.length() > LOGIN_MAX) {
            return "Логин — от " + LOGIN_MIN + " до " + LOGIN_MAX + " символов";
        }
        if (!login.matches("[A-Za-z0-9_]+")) {
            return "Логин может содержать только латинские буквы, цифры и _";
        }
        return null;
    }

    private static String passwordProblem(String password) {
        if (password.isEmpty()) {
            return "Введите пароль";
        }
        if (password.length() < PASSWORD_MIN) {
            return "Пароль — минимум " + PASSWORD_MIN + " символов";
        }
        if (password.length() > PASSWORD_MAX) {
            return "Пароль — не длиннее " + PASSWORD_MAX + " символов";
        }
        if (!containsLetterAndDigit(password)) {
            return "Пароль должен содержать хотя бы одну букву и одну цифру";
        }
        return null;
    }

    private static String confirmationProblem(String password, String confirmPassword) {
        if (confirmPassword.isEmpty()) {
            return "Повторите пароль";
        }
        if (!confirmPassword.equals(password)) {
            return "Пароли не совпадают";
        }
        return null;
    }

    private static boolean containsLetterAndDigit(String text) {
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (char symbol : text.toCharArray()) {
            if (Character.isLetter(symbol)) {
                hasLetter = true;
            }
            if (Character.isDigit(symbol)) {
                hasDigit = true;
            }
        }
        return hasLetter && hasDigit;
    }
}
