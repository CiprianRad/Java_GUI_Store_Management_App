package domainTest.entities;

import domain.IDGenerator.IDGenerator;
import domain.entities.Product;
import org.junit.jupiter.api.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class ProductTest {

    private static final String TEST_FILE = "test_product_id.txt";

    @BeforeEach
    void setUp() throws IOException {
        try (FileWriter fw = new FileWriter(TEST_FILE, false)) {
            fw.write("100");
        }
    }

    @AfterEach
    void cleanUp() {
        new File(TEST_FILE).delete();
    }

    @Test
    void testProductConstructorIncrementsIdAndWritesFile() {
        Product p1 = new Product("Food", "Banana", 10);
        Product p2 = new Product("Food", "Apple", 12);

        assertNotEquals(p1.getId(), p2.getId());
        assertTrue(p2.getId() > p1.getId());

        IDGenerator generator = new IDGenerator("src/domain/data/product_id");
        int writtenId = generator.ReadFile();
        assertTrue(writtenId >= p2.getId());
    }

    @Test
    void testProductFieldsAndSetters() {
        Product product = new Product(10, "Tech", "Mouse", 30);
        assertEquals("Tech", product.getCategory());
        assertEquals("Mouse", product.getName());
        assertEquals(30, product.getPrice());
        assertEquals(10, product.getId());

        product.setCategory("Office");
        product.setName("Keyboard");
        product.setPrice(50);

        assertEquals("Office", product.getCategory());
        assertEquals("Keyboard", product.getName());
        assertEquals(50, product.getPrice());
    }

    @Test
    void testProductToString() {
        Product product = new Product(1, "Fruit", "Banana", 5);
        String text = product.toString();
        assertTrue(text.contains("id: 1"));
        assertTrue(text.contains("Fruit"));
        assertTrue(text.contains("Banana"));
        assertTrue(text.contains("5"));
    }

    @Test
    void testEqualsSameId() {
        Product p1 = new Product(1, "Fruit", "Banana", 10);
        Product p2 = new Product(1, "Fruit", "Apple", 15);
        Product p3 = new Product(2, "Fruit", "Banana", 10);

        assertEquals(p1, p2);
        assertNotEquals(p1, p3);
    }
}
