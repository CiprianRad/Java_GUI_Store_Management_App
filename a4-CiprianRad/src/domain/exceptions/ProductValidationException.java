package domain.exceptions;

public class ProductValidationException extends EntityValidationException {
    public ProductValidationException(String message) {
        super(message);
    }
}
