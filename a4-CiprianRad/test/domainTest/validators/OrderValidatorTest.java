package domainTest.validators;

import domain.exceptions.IllegalOrderException;
import domain.entities.Order;
import domain.validators.OrderValidator;
import domain.entities.Product;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class OrderValidatorTest {

    private final OrderValidator validator = new OrderValidator();
    private final Date now = new Date();

    @Test
    void testValidOrder() {
        Product p = new Product(1, "Tech", "Mouse", 30);
        List<Product> products = List.of(p);
        Order order = new Order(10, products, now);

        assertDoesNotThrow(() -> validator.validate(order));
    }

    @Test
    void constructor_withEmptyProducts_throws() {
        List<Product> products = new ArrayList<>();
        assertThrows(IllegalOrderException.class, () -> new Order(10, products, now));
    }

    @Test
    void constructor_withNullProducts_throws() {
        assertThrows(IllegalOrderException.class, () -> new Order(10, null, now));
    }

    @Test
    void validate_withEmptyProducts_throws() {
        // create order with one product so constructor is OK
        Product p = new Product(1, "Cat", "Name", 10);
        Order order = new Order(1, List.of(p), now);

        // make it invalid
        order.setProducts(new ArrayList<>());

        assertThrows(IllegalOrderException.class, () -> validator.validate(order));
    }

    @Test
    void validate_withNullProducts_throws() {
        Product p = new Product(1, "Cat", "Name", 10);
        Order order = new Order(1, List.of(p), now);

        order.setProducts(null);

        assertThrows(IllegalOrderException.class, () -> validator.validate(order));
    }



    @Test
    void testEmptyProductListThrows_validatorDirect() {
        Product p = new Product(1, "Tech", "Mouse", 30);
        Order order = new Order(1, List.of(p), now); // valid at construction
        order.setProducts(new ArrayList<>());        // now invalid
        assertThrows(IllegalOrderException.class, () -> validator.validate(order));
    }

    @Test
    void testNullProductListThrows_validatorDirect() {
        Product p = new Product(1, "Tech", "Mouse", 30);
        Order order = new Order(1, List.of(p), now);
        order.setProducts(null);
        assertThrows(IllegalOrderException.class, () -> validator.validate(order));
    }


}

