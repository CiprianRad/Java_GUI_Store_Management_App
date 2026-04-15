package domain.exceptions;

public class IllegalOrderException extends EntityValidationException {
    public IllegalOrderException(String message) {
        super(message);
    }
}
