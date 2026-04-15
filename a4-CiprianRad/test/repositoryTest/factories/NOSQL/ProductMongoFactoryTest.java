package repositoryTest.factories.NOSQL;

import domain.entities.Product;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import repository.factories.NOSQL.ProductMongoFactory;

import static org.junit.jupiter.api.Assertions.*;

class ProductMongoFactoryTest {

    private final ProductMongoFactory factory = new ProductMongoFactory();

    @Test
    void testToDocument_ValidProduct() {
        // Arrange
        Product product = new Product(1, "Electronics", "Laptop", 1000);

        // Act
        Document doc = factory.toDocument(product);

        // Assert
        assertEquals(1, doc.getInteger("_id"));
        assertEquals("Laptop", doc.getString("name"));
        assertEquals("Electronics", doc.getString("category"));
        assertEquals(1000, doc.getInteger("price"));
    }

    @Test
    void testFromDocument_ValidDocument() {
        // Arrange
        Document doc = new Document()
                .append("_id", 2)
                .append("name", "Phone")
                .append("category", "Mobile")
                .append("price", 500);

        // Act
        Product product = factory.fromDocument(doc);

        // Assert
        assertEquals(2, product.getId());
        assertEquals("Phone", product.getName());
        assertEquals("Mobile", product.getCategory());
        assertEquals(500, product.getPrice());
    }
}