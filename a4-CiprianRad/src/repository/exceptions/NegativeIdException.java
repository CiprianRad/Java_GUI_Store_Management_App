package repository.exceptions;


public class NegativeIdException extends RepositoryException {
    private final String message;

    public NegativeIdException(String message) {
        super(message);
        this.message = message;
    }
    public String getMessage() {
        return message;
    }
}