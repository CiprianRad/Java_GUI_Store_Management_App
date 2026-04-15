package repositoryTest.repositories.binary;



import domain.entities.Product;
import domain.validators.ProductValidator;
import org.junit.jupiter.api.*;
import repository.exceptions.ObjectNotFoundException;
import repository.exceptions.RepositoryException;
import repository.repositories.binary.BinaryFileRepository;

import java.io.IOException;
import java.nio.file.*;

import static org.junit.jupiter.api.Assertions.*;

class BinaryFileRepositoryTest {

    private BinaryFileRepository<Product> repo;
    private Path tempFile;
    private ProductValidator validator;

    @BeforeEach
    void setUp() throws IOException {
        tempFile = Files.createTempFile("products", ".bin");

        // Ensure the file exists but is empty (BinaryFileRepository can handle empty files)
        Files.write(tempFile, new byte[0]);

        validator = new ProductValidator();
        repo = new BinaryFileRepository<>(validator, tempFile);
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(tempFile);
    }

    @Test
    void add_shouldPersistAndLoad() throws RepositoryException {
        Product p = new Product(1, "Electronics", "Laptop", 3000);
        repo.add(p);

        // reload repo from the same file
        BinaryFileRepository<Product> reloadRepo = new BinaryFileRepository<>(validator, tempFile);

        Product stored = reloadRepo.getById(1);
        assertNotNull(stored);
        assertEquals("Laptop", stored.getName());
        assertEquals(3000, stored.getPrice());
    }

    @Test
    void update_shouldPersistChanges() throws RepositoryException {
        Product p = new Product(1, "Electronics", "Laptop", 3000);
        repo.add(p);

        Product updated = new Product(1, "Electronics", "Laptop Pro", 3500);
        repo.update(updated);

        BinaryFileRepository<Product> reloadRepo = new BinaryFileRepository<>(validator, tempFile);
        Product stored = reloadRepo.getById(1);

        assertEquals("Laptop Pro", stored.getName());
        assertEquals(3500, stored.getPrice());
    }

    @Test
    void delete_shouldRemoveAndPersist() throws RepositoryException {
        Product p1 = new Product(1, "Electronics", "Laptop", 3000);
        Product p2 = new Product(2, "Books", "Clean Code", 100);
        repo.add(p1);
        repo.add(p2);

        repo.delete(1);

        BinaryFileRepository<Product> reloadRepo = new BinaryFileRepository<>(validator, tempFile);
        assertThrows(ObjectNotFoundException.class, () -> reloadRepo.getById(1));
        assertEquals(1, reloadRepo.getAll().size());
    }

    @Test
    void clear_shouldRemoveAllAndPersist() throws RepositoryException {
        repo.add(new Product(1, "Electronics", "Laptop", 3000));
        repo.add(new Product(2, "Books", "Clean Code", 100));

        repo.clear();

        BinaryFileRepository<Product> reloadRepo = new BinaryFileRepository<>(validator, tempFile);
        assertTrue(reloadRepo.getAll().isEmpty());
    }

    @Test
    void constructor_shouldHandleMissingFileGracefully() {
        Path missing = tempFile.getParent().resolve("missing.bin");
        assertDoesNotThrow(() -> new BinaryFileRepository<>(validator, missing));
    }
}
