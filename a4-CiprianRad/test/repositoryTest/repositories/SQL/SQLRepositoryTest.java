package repositoryTest.repositories.SQL;

import domain.entities.Order;
import domain.entities.Product;
import domain.validators.IValidator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.factories.SQL.OrderSQLFactory;
import repository.factories.SQL.ProductSQLFactory;
import repository.repositories.DB.SQL.SQLRepository;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class SQLRepositoryTest {

    private String tempDbPath;
    private IValidator<Product> mockProductValidator;
    private IValidator<Order> mockOrderValidator;

    @BeforeEach
    void setUp() throws IOException {
        // Create a temp file path for testing
        File tempFile = Files.createTempFile("test_store", ".db").toFile();
        tempDbPath = tempFile.getAbsolutePath();

        mockProductValidator = mock(IValidator.class);
        mockOrderValidator = mock(IValidator.class);
    }

    @AfterEach
    void tearDown() throws IOException {
        // Clean up temp DB
        Files.deleteIfExists(new File(tempDbPath).toPath());
    }

    @Test
    void testAddAndGetProduct() {
        // 1. Initialize Repo
        SQLRepository<Product> repo = new SQLRepository<>(tempDbPath, "products", new ProductSQLFactory(), mockProductValidator);

        // 2. Add Product
        Product p = new Product(1, "TestCat", "TestName", 50);
        repo.add(p);

        // 3. Verify in Memory
        assertEquals(1, repo.getAll().size());
        assertEquals("TestName", repo.getById(1).getName());

        // 4. Verify Persistence (Reload Repo)
        SQLRepository<Product> repo2 = new SQLRepository<>(tempDbPath, "products", new ProductSQLFactory(), mockProductValidator);
        assertEquals(1, repo2.getAll().size());
        assertEquals("TestName", repo2.getById(1).getName());
    }

    @Test
    void testUpdateProduct() {
        SQLRepository<Product> repo = new SQLRepository<>(tempDbPath, "products", new ProductSQLFactory(), mockProductValidator);
        Product p = new Product(1, "Cat1", "Name1", 10);
        repo.add(p);

        // Update
        p.setName("UpdatedName");
        repo.update(p);

        // Verify Persistence
        SQLRepository<Product> repo2 = new SQLRepository<>(tempDbPath, "products", new ProductSQLFactory(), mockProductValidator);
        assertEquals("UpdatedName", repo2.getById(1).getName());
    }

    @Test
    void testDeleteProduct() {
        SQLRepository<Product> repo = new SQLRepository<>(tempDbPath, "products", new ProductSQLFactory(), mockProductValidator);
        Product p = new Product(1, "Cat1", "Name1", 10);
        repo.add(p);

        repo.delete(1);

        assertTrue(repo.getAll().isEmpty());

        // Verify Persistence
        SQLRepository<Product> repo2 = new SQLRepository<>(tempDbPath, "products", new ProductSQLFactory(), mockProductValidator);
        assertTrue(repo2.getAll().isEmpty());
    }

    @Test
    void testOrderPersistenceWithRelations() {
        // We need a separate repo for products because SQLRepository saves them in different tables
        // Setup: Create Product Repo and add a product
        SQLRepository<Product> prodRepo = new SQLRepository<>(tempDbPath, "products", new ProductSQLFactory(), mockProductValidator);
        Product p = new Product(10, "Tech", "Laptop", 1000);
        prodRepo.add(p);

        // Setup: Create Order Repo
        SQLRepository<Order> orderRepo = new SQLRepository<>(tempDbPath, "orders", new OrderSQLFactory(), mockOrderValidator);
        Order o = new Order(500, List.of(p), new Date());

        // Act: Save Order
        orderRepo.add(o);

        // Assert: Reload and check relationships
        SQLRepository<Order> reloadedOrderRepo = new SQLRepository<>(tempDbPath, "orders", new OrderSQLFactory(), mockOrderValidator);
        Order loadedOrder = reloadedOrderRepo.getById(500);

        assertNotNull(loadedOrder);
        assertEquals(1, loadedOrder.getProducts().size());
        assertEquals(10, loadedOrder.getProducts().get(0).getId()); // Check if Foreign Key fetch worked
    }
}