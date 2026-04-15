package serviceTest;

import domain.entities.Product;
import domain.validators.ProductValidator;
import org.junit.jupiter.api.*;

import repository.repositories.InMemoryRepository;
import repository.repositories.interfaces.IRepository;
import repository.exceptions.ObjectNotFoundException;
import service.ProductService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {

    private ProductService service;
    private IRepository<Product> repo;

    @BeforeEach
    void setUp() {
        repo = new InMemoryRepository<>(new ProductValidator());
        service = new ProductService(repo);
    }

    @Test
    void save_shouldAddProduct() {
        Product p = new Product(1, "Electronics", "Laptop", 3000);
        service.save(p);

        Product stored = service.getById(1);
        assertNotNull(stored);
        assertEquals("Laptop", stored.getName());
        assertEquals(3000, stored.getPrice());
    }

    @Test
    void delete_shouldRemoveProduct() {
        Product p = new Product(1, "Electronics", "Laptop", 3000);
        service.save(p);

        service.delete(1);

        // Verify the product is no longer in the repository
        assertThrows(ObjectNotFoundException.class, () -> service.getById(1));
        assertTrue(service.getAll().isEmpty());
    }


    @Test
    void update_shouldModifyExistingProduct() {
        Product p = new Product(1, "Electronics", "Laptop", 3000);
        service.save(p);

        Product updated = new Product(1, "Electronics", "Laptop Pro", 3500);
        service.update(updated);

        Product stored = service.getById(1);
        assertEquals("Laptop Pro", stored.getName());
        assertEquals(3500, stored.getPrice());
    }

    @Test
    void getAll_shouldReturnAllProducts() {
        Product p1 = new Product(1, "Electronics", "Laptop", 3000);
        Product p2 = new Product(2, "Books", "Clean Code", 100);
        service.save(p1);
        service.save(p2);

        List<Product> all = service.getAll();
        assertEquals(2, all.size());
        assertTrue(all.contains(p1));
        assertTrue(all.contains(p2));
    }

    @Test
    void getById_shouldReturnCorrectProduct() {
        Product p1 = new Product(1, "Electronics", "Laptop", 3000);
        Product p2 = new Product(2, "Books", "Clean Code", 100);
        service.save(p1);
        service.save(p2);

        Product stored = service.getById(2);
        assertNotNull(stored);
        assertEquals("Clean Code", stored.getName());
    }

    @Test
    void getRepository_shouldReturnRepository() {
        assertEquals(repo, service.getRepository());
    }
}

