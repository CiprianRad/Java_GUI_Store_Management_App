package repositoryTest.repositories.text;
import domain.entities.Product;
import domain.validators.ProductValidator;
import org.junit.jupiter.api.*;
import repository.factories.text.ProductFactory;
import repository.repositories.text.TextFileRepository;

import java.io.IOException;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class TextFileRepositoryTest {

    private Path tempFile;
    private TextFileRepository<Product> repo;
    private ProductValidator validator;
    private ProductFactory factory;

    @BeforeEach
    void setUp() throws IOException {
        tempFile = Files.createTempFile("products", ".txt");
        validator = new ProductValidator();
        factory = new ProductFactory();
        repo = new TextFileRepository<>(validator, tempFile, factory);
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(tempFile);
    }

    @Test
    void load_shouldReadExistingFile() throws IOException {
        String content = "1;Electronics;Laptop;3000\n2;Books;Clean Code;100";
        Files.writeString(tempFile, content);

        repo = new TextFileRepository<>(validator, tempFile, factory);

        assertEquals(2, repo.getAll().size());
        assertEquals("Laptop", repo.getById(1).getName());
        assertEquals("Clean Code", repo.getById(2).getName());
    }

    @Test
    void add_shouldPersistToFile() throws IOException {
        Product p = new Product(1, "Electronics", "Mouse", 50);

        repo.add(p);

        String fileContent = Files.readString(tempFile);
        assertTrue(fileContent.contains("1;Electronics;Mouse;50"));
    }

    @Test
    void update_shouldModifyAndPersist() throws IOException {
        Product p = new Product(1, "Electronics", "Mouse", 50);
        repo.add(p);

        Product updated = new Product(1, "Electronics", "Mouse Pro", 70);
        repo.update(updated);

        String fileContent = Files.readString(tempFile);
        assertTrue(fileContent.contains("1;Electronics;Mouse Pro;70"));
    }

    @Test
    void delete_shouldRemoveFromFile() throws IOException {
        repo.add(new Product(1, "Electronics", "Laptop", 3000));
        repo.add(new Product(2, "Books", "Clean Code", 100));

        repo.delete(1);

        String content = Files.readString(tempFile);
        assertFalse(content.contains("Laptop"));
        assertTrue(content.contains("Clean Code"));
    }

    @Test
    void clear_shouldEmptyMemoryAndFile() throws IOException {
        repo.add(new Product(1, "Electronics", "Laptop", 3000));
        repo.clear();

        assertTrue(repo.getAll().isEmpty());
        assertTrue(Files.readString(tempFile).isEmpty());
    }

    @Test
    void constructor_shouldHandleMissingFileGracefully() {
        Path nonExistent = tempFile.getParent().resolve("missing.txt");
        assertDoesNotThrow(() -> new TextFileRepository<>(validator, nonExistent, factory));
    }
}


