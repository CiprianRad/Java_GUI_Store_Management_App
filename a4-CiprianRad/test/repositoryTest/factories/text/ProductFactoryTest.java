package repositoryTest.factories.text;

import domain.entities.Product;
import domain.exceptions.EntityValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.factories.text.ProductFactory;
import repository.exceptions.RepositoryException;

import static org.junit.jupiter.api.Assertions.*;

class ProductFactoryTest {

    private ProductFactory factory;

    @BeforeEach
    void setUp() {
        factory = new ProductFactory();
    }

    @Test
    void toLine_and_fromTokens_roundTrip() throws RepositoryException, EntityValidationException {
        Product p = new Product(1, "Electronics", "Laptop", 3000);

        String line = factory.toLine(p);
        String[] tokens = line.split(";");

        Product parsed = factory.fromTokens(tokens);

        assertEquals(p.getId(), parsed.getId());
        assertEquals(p.getCategory(), parsed.getCategory());
        assertEquals(p.getName(), parsed.getName());
        assertEquals(p.getPrice(), parsed.getPrice());
    }

    @Test
    void fromTokens_invalidNumberOfTokens_throws() {
        String[] tokens = {"1", "Electronics"};
        assertThrows(RepositoryException.class, () -> factory.fromTokens(tokens));
    }

    @Test
    void fromTokens_emptyFields_throws() {
        String[] tokens1 = {"", "Electronics", "Laptop", "3000"};
        String[] tokens2 = {"1", "", "Laptop", "3000"};
        String[] tokens3 = {"1", "Electronics", "", "3000"};
        String[] tokens4 = {"1", "Electronics", "Laptop", ""};

        assertThrows(EntityValidationException.class, () -> factory.fromTokens(tokens1));
        assertThrows(EntityValidationException.class, () -> factory.fromTokens(tokens2));
        assertThrows(EntityValidationException.class, () -> factory.fromTokens(tokens3));
        assertThrows(EntityValidationException.class, () -> factory.fromTokens(tokens4));
    }

    @Test
    void toLine_handlesNewlinesAndTrims() throws RepositoryException, EntityValidationException {
        Product p = new Product(1, "Cat", "Hello\nWorld", 10);
        String line = factory.toLine(p);
        assertTrue(line.contains("Hello World")); // safe() effect tested indirectly
    }

}
