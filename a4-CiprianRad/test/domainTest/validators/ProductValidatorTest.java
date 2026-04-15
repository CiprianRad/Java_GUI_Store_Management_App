package domainTest.validators;

import domain.entities.Product;
import domain.exceptions.ProductValidationException;
import domain.validators.ProductValidator;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ProductValidatorTest {

    private final ProductValidator validator = new ProductValidator();

    @Test
    void testValidProduct() {
        Product p = new Product(1, "Tech", "Mouse", 30);
        assertDoesNotThrow(() -> validator.validate(p));
    }

    @Test
    void testNegativePriceThrowsException() {
        Product p = new Product(1, "Tech", "Mouse", -5);
        ProductValidationException ex = assertThrows(
                ProductValidationException.class,
                () -> validator.validate(p)
        );
        assertTrue(ex.getMessage().contains("price"));
    }

    @Test
    void testEmptyNameThrowsException() {
        Product p = new Product(1, "Tech", "", 10);
        ProductValidationException ex = assertThrows(
                ProductValidationException.class,
                () -> validator.validate(p)
        );
        assertTrue(ex.getMessage().contains("name"));
    }

    @Test
    void testEmptyCategoryThrowsException() {
        Product p = new Product(1, "", "Mouse", 10);
        ProductValidationException ex = assertThrows(
                ProductValidationException.class,
                () -> validator.validate(p)
        );
        assertTrue(ex.getMessage().contains("category"));
    }

    @Test
    void testNullFieldsThrowException() {
        Product p1 = new Product(1, null, "Mouse", 10);
        assertThrows(ProductValidationException.class, () -> validator.validate(p1));

        Product p2 = new Product(1, "Tech", null, 10);
        assertThrows(ProductValidationException.class, () -> validator.validate(p2));
    }
}
