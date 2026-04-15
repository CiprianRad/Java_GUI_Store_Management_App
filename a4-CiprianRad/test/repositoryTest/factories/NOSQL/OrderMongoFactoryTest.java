package repositoryTest.factories.NOSQL;

import domain.entities.Order;
import domain.entities.Product;
import domain.exceptions.IllegalOrderException;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import repository.factories.NOSQL.OrderMongoFactory;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderMongoFactoryTest {

    private final OrderMongoFactory factory = new OrderMongoFactory();

    @Test
    void testToDocument_OrderWithProducts() {

        Product p1 = new Product(10, "Fruit", "Apple", 2);
        Product p2 = new Product(11, "Fruit", "Banana", 1);
        Date date = new Date();
        Order order = new Order(999, List.of(p1, p2), date);

        Document doc = factory.toDocument(order);

        assertEquals(999, doc.getInteger("_id"));
        assertEquals(date, doc.getDate("delivery_date"));

        List<Document> productDocs = doc.getList("products", Document.class);
        assertEquals(2, productDocs.size());
        assertEquals("Apple", productDocs.get(0).getString("name"));
        assertEquals("Banana", productDocs.get(1).getString("name"));
    }

    @Test
    void testFromDocument_DocumentWithProducts() {
        // Arrange
        Document p1Doc = new Document("_id", 10).append("name", "Apple").append("category", "Fruit").append("price", 2);
        Document p2Doc = new Document("_id", 11).append("name", "Banana").append("category", "Fruit").append("price", 1);

        Date date = new Date();
        Document orderDoc = new Document()
                .append("_id", 999)
                .append("delivery_date", date)
                .append("products", List.of(p1Doc, p2Doc));

        // Act
        Order order = factory.fromDocument(orderDoc);

        // Assert
        assertEquals(999, order.getId());
        assertEquals(date, order.getDelivary_date());
        assertEquals(2, order.getProducts().size());
        assertEquals("Banana", order.getProducts().get(1).getName());
    }

    @Test
    void testFromDocument_NullProducts() {
        Document orderDoc = new Document()
                .append("_id", 888)
                .append("delivery_date", new Date());

        assertThrows(IllegalOrderException.class, () -> factory.fromDocument(orderDoc)); }
}
