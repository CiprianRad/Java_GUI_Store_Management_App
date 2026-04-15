package repositoryTest.repositories.JSON;

import domain.entities.Product;
import domain.validators.ProductValidator;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.junit.jupiter.api.*;
import repository.repositories.JSON.JSONFileRepository;
import repository.factories.JSON.ProductJSONFactory;

import java.io.IOException;
import java.nio.file.*;

import static org.junit.jupiter.api.Assertions.*;

class JSONFileRepositoryTest {

    private Path tempFile;
    private JSONFileRepository<Product> repo;
    private ProductValidator validator;
    private ProductJSONFactory factory;
    private final String arrayKey = "products";

    @BeforeEach
    void setUp() throws IOException {
        tempFile = Files.createTempFile("products", ".json");

        // Pre-populate file with empty array to avoid parse errors
        JSONObject root = new JSONObject();
        root.put(arrayKey, new JSONArray());
        Files.writeString(tempFile, root.toJSONString());

        // Initialize the repo with your real validator and JSON factory
        validator = new ProductValidator();
        factory = new ProductJSONFactory();
        repo = new JSONFileRepository<>(validator, factory, tempFile, arrayKey);
    }


    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(tempFile);
    }

    @Test
    void load_shouldReadExistingJSON() throws IOException {
        JSONObject p1 = factory.toJSON(new Product(1, "Electronics", "Laptop", 3000));
        JSONObject p2 = factory.toJSON(new Product(2, "Books", "Clean Code", 100));

        JSONArray array = new JSONArray();
        array.add(p1);
        array.add(p2);

        JSONObject root = new JSONObject();
        root.put(arrayKey, array);
        Files.writeString(tempFile, root.toJSONString());

        repo = new JSONFileRepository<>(validator, factory, tempFile, arrayKey);

        assertEquals(2, repo.getAll().size());
        assertEquals("Laptop", repo.getById(1).getName());
        assertEquals("Clean Code", repo.getById(2).getName());
    }

    @Test
    void add_shouldPersistToJSONFile() throws IOException {
        Product p = new Product(1, "Electronics", "Mouse", 50);
        repo.add(p);

        String content = Files.readString(tempFile);
        assertTrue(content.contains("\"name\":\"Mouse\""));
        assertTrue(content.contains("\"category\":\"Electronics\""));
    }

    @Test
    void update_shouldPersistChanges() throws IOException {
        Product p = new Product(1, "Electronics", "Mouse", 50);
        repo.add(p);

        Product updated = new Product(1, "Electronics", "Mouse Pro", 70);
        repo.update(updated);

        String content = Files.readString(tempFile);
        assertTrue(content.contains("\"name\":\"Mouse Pro\""));
        assertTrue(content.contains("\"price\":70"));
    }

    @Test
    void delete_shouldRemoveEntity() throws IOException {
        Product p1 = new Product(1, "Electronics", "Laptop", 3000);
        Product p2 = new Product(2, "Books", "Clean Code", 100);
        repo.add(p1);
        repo.add(p2);

        repo.delete(1);

        String content = Files.readString(tempFile);
        assertFalse(content.contains("\"name\":\"Laptop\""));
        assertTrue(content.contains("\"name\":\"Clean Code\""));
    }

    @Test
    void multipleAdds_shouldPersistAllEntities() throws IOException {
        Product p1 = new Product(1, "Electronics", "Laptop", 3000);
        Product p2 = new Product(2, "Books", "Clean Code", 100);
        repo.add(p1);
        repo.add(p2);

        assertEquals(2, repo.getAll().size());

        String content = Files.readString(tempFile);
        assertTrue(content.contains("\"name\":\"Laptop\""));
        assertTrue(content.contains("\"name\":\"Clean Code\""));
    }

    @Test
    void constructor_shouldHandleMissingFileGracefully() {
        Path missing = tempFile.getParent().resolve("missing.json");
        assertDoesNotThrow(() -> new JSONFileRepository<>(validator, factory, missing, arrayKey));
    }
}

