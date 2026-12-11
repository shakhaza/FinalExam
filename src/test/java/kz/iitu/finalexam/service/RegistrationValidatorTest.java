package kz.iitu.finalexam.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistrationValidatorTest {

    private final RegistrationValidator validator = new RegistrationValidator();

    private List<ValidationError> validate(String fullName, String login, String password, String confirm) {
        return validator.validate(new RegistrationForm(fullName, login, password, confirm));
    }

    private static List<String> messages(List<ValidationError> errors, FormField field) {
        return new ValidationException(errors).messagesFor(field);
    }

    @Test
    void validFormHasNoErrors() {
        assertTrue(validate("Иван Петров", "ivan_01", "secret1", "secret1").isEmpty());
    }

    // ---------------------------------------------------------------- логин

    @ParameterizedTest
    @ValueSource(strings = {"abc", "user_01", "A_B", "abcdefghij0123456789"})
    void acceptsValidLogins(String login) {
        assertTrue(messages(validate("Иван", login, "secret1", "secret1"), FormField.LOGIN).isEmpty());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "''                     | Введите логин",
            "ab                     | Логин — от 3 до 20 символов",
            "abcdefghij0123456789x  | Логин — от 3 до 20 символов",
            "иван                   | Логин может содержать только латинские буквы, цифры и _",
            "bad-login              | Логин может содержать только латинские буквы, цифры и _",
            "bad.login              | Логин может содержать только латинские буквы, цифры и _",
            "'bad login'            | Логин может содержать только латинские буквы, цифры и _"
    })
    void rejectsInvalidLogins(String login, String expectedMessage) {
        assertEquals(List.of(expectedMessage), messages(validate("Иван", login, "secret1", "secret1"), FormField.LOGIN));
    }

    // ---------------------------------------------------------------- пароль

    @ParameterizedTest
    @ValueSource(strings = {"abc123", "пароль1", "A1b2C3d4", "      1a"})
    void acceptsValidPasswords(String password) {
        assertTrue(messages(validate("Иван", "ivan", password, password), FormField.PASSWORD).isEmpty());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "''      | Введите пароль",
            "a1b2c   | Пароль — минимум 6 символов",
            "abcdef  | Пароль должен содержать хотя бы одну букву и одну цифру",
            "123456  | Пароль должен содержать хотя бы одну букву и одну цифру",
            "!!!!!!  | Пароль должен содержать хотя бы одну букву и одну цифру"
    })
    void rejectsInvalidPasswords(String password, String expectedMessage) {
        assertEquals(List.of(expectedMessage),
                messages(validate("Иван", "ivan", password, password), FormField.PASSWORD));
    }

    @Test
    void rejectsTooLongPassword() {
        String password = "a1".repeat(65); // 130 символов
        assertEquals(List.of("Пароль — не длиннее 128 символов"),
                messages(validate("Иван", "ivan", password, password), FormField.PASSWORD));
    }

    @Test
    void confirmationMustMatch() {
        assertEquals(List.of("Пароли не совпадают"),
                messages(validate("Иван", "ivan", "secret1", "secret2"), FormField.CONFIRM_PASSWORD));
        assertEquals(List.of("Повторите пароль"),
                messages(validate("Иван", "ivan", "secret1", ""), FormField.CONFIRM_PASSWORD));
    }

    // ---------------------------------------------------------------- имя и всё вместе

    @Test
    void fullNameIsRequiredAndLimited() {
        assertEquals(List.of("Введите имя"), messages(validate("   ", "ivan", "secret1", "secret1"), FormField.FULL_NAME));
        assertEquals(List.of("Имя — не длиннее 100 символов"),
                messages(validate("я".repeat(101), "ivan", "secret1", "secret1"), FormField.FULL_NAME));
    }

    @Test
    void emptyFormReportsAllFieldsAtOnce() {
        List<ValidationError> errors = validate(null, null, null, null);

        assertEquals(4, errors.size());
        assertEquals(FormField.FULL_NAME, errors.get(0).getField());
        assertEquals(FormField.LOGIN, errors.get(1).getField());
        assertEquals(FormField.PASSWORD, errors.get(2).getField());
        assertEquals(FormField.CONFIRM_PASSWORD, errors.get(3).getField());
    }

    @Test
    void formTrimsNameAndLoginButNotPassword() {
        RegistrationForm form = new RegistrationForm("  Иван  ", " ivan ", " secret1 ", " secret1 ");

        assertEquals("Иван", form.getFullName());
        assertEquals("ivan", form.getLogin());
        assertEquals(" secret1 ", form.getPassword());
        assertTrue(validator.validate(form).isEmpty());
    }

    @Test
    void passwordRuleWorksForAnyField() {
        assertEquals(List.of(new ValidationError(FormField.NEW_PASSWORD, "Пароль — минимум 6 символов")),
                validator.validatePassword(FormField.NEW_PASSWORD, "a1"));
    }
}
