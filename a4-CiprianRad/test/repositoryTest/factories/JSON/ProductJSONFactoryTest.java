package repositoryTest.factories.JSON;

import domain.exceptions.EntityValidationException;
import domain.entities.Product;
import org.json.simple.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.factories.JSON.ProductJSONFactory;

import static org.junit.jupiter.api.Assertions.*;


import repository.exceptions.RepositoryException;

class ProductJSONFactoryTest {

    private ProductJSONFactory factory;

    @BeforeEach
    void setUp() {
        factory = new ProductJSONFactory();
    }

    @Test
    void testFromJSON_ValidInput() throws RepositoryException, EntityValidationException {
        // Arrange
        JSONObject json = new JSONObject();
        json.put("id", 101L);
        json.put("category", "Electronics");
        json.put("name", "Headphones");
        json.put("price", 299L);

        // Act
        Product product = factory.fromJSON(json);

        // Assert
        assertNotNull(product);
        assertEquals(101, product.getId());
        assertEquals("Electronics", product.getCategory());
        assertEquals("Headphones", product.getName());
        assertEquals(299, product.getPrice());
    }

    @Test
    void testToJSON_ValidProduct() {
        // Arrange
        Product product = new Product(200, "Books", "Clean Code", 50);

        // Act
        JSONObject json = factory.toJSON(product);

        // Assert
        assertNotNull(json);
        assertEquals(200, json.get("id"));
        assertEquals("Books", json.get("category"));
        assertEquals("Clean Code", json.get("name"));
        assertEquals(50, json.get("price"));
    }

    @Test
    void testToJSONAndBack_RoundTrip() throws RepositoryException, EntityValidationException {

        Product original = new Product(500, "Toys", "Lego Set", 120);
        JSONObject json = factory.toJSON(original);


        Product result = factory.fromJSON(json);


        assertEquals(original.getId(), result.getId());
        assertEquals(original.getCategory(), result.getCategory());
        assertEquals(original.getName(), result.getName());
        assertEquals(original.getPrice(), result.getPrice());
    }

    @Test
    void testFromJSON_MissingFields() {
        JSONObject json = new JSONObject();
        json.put("id", 1L);
        json.put("name", "Test Product");

        assertThrows(NullPointerException.class, () -> factory.fromJSON(json));
    }

    @Test
    void testFromJSON_InvalidTypes() {
        JSONObject json = new JSONObject();
        json.put("id", "wrongType");
        json.put("category", "Category");
        json.put("name", "Product");
        json.put("price", 100L);

        assertThrows(ClassCastException.class, () -> factory.fromJSON(json));
    }
}
