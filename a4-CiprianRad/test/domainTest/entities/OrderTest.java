package domainTest.entities;

import domain.IDGenerator.IDGenerator;
import domain.exceptions.IllegalOrderException;
import domain.entities.Product;
import org.junit.jupiter.api.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import domain.entities.Order;

import static org.junit.jupiter.api.Assertions.*;

public class OrderTest {

    private static final String TEST_FILE = "test_order_id.txt";
    private Product p1, p2;
    private List<Product> products;
    private Date date;

    @BeforeEach
    void setUp() throws IOException {
        // Prepare a file with known initial ID
        try (FileWriter fw = new FileWriter(TEST_FILE, false)) {
            fw.write("200");
        }

        // Create some products
        p1 = new Product(1, "Tech", "Mouse", 30);
        p2 = new Product(2, "Tech", "Keyboard", 50);
        products = Arrays.asList(p1, p2);

        date = new Date();
    }

    @AfterEach
    void cleanUp() {
        new File(TEST_FILE).delete();
    }

    @Test
    void testOrderConstructorIncrementsIdAndWritesFile() {
        Order o1 = new Order(products, date);
        Order o2 = new Order(products, date);

        assertNotEquals(o1.getId(), o2.getId(), "Each new order should have a unique incremented ID");
        assertTrue(o2.getId() > o1.getId());

        // File should be updated to latest ID
        IDGenerator generator = new IDGenerator("src/domain/data/order_id");
        int current = generator.ReadFile();
        assertTrue(current >= o2.getId());
    }

    @Test
    void testOrderFieldsAndSetters() {
        Order order = new Order(50, products, date);
        assertEquals(products, order.getProducts());
        assertEquals(date, order.getDelivary_date());
        assertEquals(50, order.getId());

        List<Product> newProducts = List.of(new Product(3, "Fruit", "Apple", 10));
        Date newDate = new Date(System.currentTimeMillis() + 86400000L); // tomorrow

        order.setProducts(newProducts);
        order.setDelivary_date(newDate);

        assertEquals(newProducts, order.getProducts());
        assertEquals(newDate, order.getDelivary_date());
    }

    @Test
    void testToStringIncludesAllFields() {
        Order order = new Order(1, products, date);
        String str = order.toString();
        assertTrue(str.contains("id: 1"));
        assertTrue(str.contains("products"));
        assertTrue(str.contains("date"));
    }

    @Test
    void testEqualsByIdOnly() {
        Order o1 = new Order(1, products, date);
        Order o2 = new Order(1, products, date);
        Order o3 = new Order(2, products, date);

        assertEquals(o1, o2);
        assertNotEquals(o1, o3);
    }

    @Test
    void testOrderValidationCalledAutomatically() {
        // The validator should throw if no products are present
        List<Product> emptyProducts = Collections.emptyList();
        assertThrows(IllegalOrderException.class, () -> new Order(emptyProducts, date));
    }
}
