package kz.iitu.finalexam.service;

/**
 * Одна ошибка валидации: поле формы и понятное сообщение на русском.
 */
public class ValidationError {

    private final FormField field;
    private final String message;

    public ValidationError(FormField field, String message) {
        this.field = field;
        this.message = message;
    }

    public FormField getField() {
        return field;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof ValidationError)) {
            return false;
        }
        ValidationError that = (ValidationError) other;
        return field == that.field && message.equals(that.message);
    }

    @Override
    public int hashCode() {
        return message.hashCode();
    }

    @Override
    public String toString() {
        return field + ": " + message;
    }
}
