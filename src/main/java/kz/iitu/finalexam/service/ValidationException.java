package kz.iitu.finalexam.service;

import java.util.ArrayList;
import java.util.List;

/**
 * Введённые данные не прошли проверку. Содержит все найденные ошибки, а не только первую,
 * чтобы интерфейс показал каждую под своим полем.
 */
public class ValidationException extends RuntimeException {

    private final List<ValidationError> errors;

    public ValidationException(List<ValidationError> errors) {
        super(joinMessages(errors));
        this.errors = new ArrayList<>(errors);
    }

    /** Исключение с одной ошибкой. */
    public static ValidationException of(FormField field, String message) {
        List<ValidationError> errors = new ArrayList<>();
        errors.add(new ValidationError(field, message));
        return new ValidationException(errors);
    }

    /** Бросить исключение, если список ошибок не пуст. */
    public static void throwIfAny(List<ValidationError> errors) {
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    public List<ValidationError> getErrors() {
        return errors;
    }

    /** Сообщения, относящиеся к конкретному полю. */
    public List<String> messagesFor(FormField field) {
        List<String> messages = new ArrayList<>();
        for (ValidationError error : errors) {
            if (error.getField() == field) {
                messages.add(error.getMessage());
            }
        }
        return messages;
    }

    private static String joinMessages(List<ValidationError> errors) {
        StringBuilder text = new StringBuilder();
        for (ValidationError error : errors) {
            if (text.length() > 0) {
                text.append('\n');
            }
            text.append(error.getMessage());
        }
        return text.toString();
    }
}
