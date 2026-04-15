package repositoryTest.repositories.memory;

import domain.entities.Product;
import domain.exceptions.ProductValidationException;
import domain.validators.ProductValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.exceptions.DuplicateIdException;
import repository.repositories.InMemoryRepository;
import repository.exceptions.ObjectNotFoundException;
import repository.exceptions.RepositoryException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryRepositoryTest {

    private InMemoryRepository<Product> repo;
    private ProductValidator validator;

    private Product p1;
    private Product p2;

    @BeforeEach
    void setUp() {
        validator = new ProductValidator();
        repo = new InMemoryRepository<>(validator);

        p1 = new Product(1, "Electronics", "Mouse", 30);
        p2 = new Product(2, "Electronics", "Keyboard", 50);
    }

    @Test
    void add_shouldAddEntity() throws RepositoryException {
        repo.add(p1);
        assertEquals(1, repo.getAll().size());
        assertEquals(p1, repo.getById(p1.getId()));
    }

    @Test
    void add_duplicateId_throws() throws RepositoryException {
        repo.add(p1);
        Product duplicate = new Product(p1.getId(), "Tech", "Duplicate", 100);
        assertThrows(DuplicateIdException.class, () -> repo.add(duplicate));
    }

    @Test
    void add_invalidEntity_throws() {
        Product invalid = new Product(3, "", "", -10); // invalid fields
        assertThrows(ProductValidationException.class, () -> repo.add(invalid));
    }

    @Test
    void delete_shouldRemoveEntity() throws RepositoryException {
        repo.add(p1);
        repo.add(p2);

        repo.delete(p1.getId());
        assertEquals(1, repo.getAll().size());
        assertThrows(ObjectNotFoundException.class, () -> repo.getById(p1.getId()));
    }

    @Test
    void delete_nonExisting_throws() {
        assertThrows(ObjectNotFoundException.class, () -> repo.delete(999));
    }

    @Test
    void getById_existing_returnsEntity() throws RepositoryException {
        repo.add(p1);
        Product result = repo.getById(p1.getId());
        assertEquals(p1, result);
    }

    @Test
    void getById_nonExisting_throws() {
        assertThrows(ObjectNotFoundException.class, () -> repo.getById(999));
    }

    @Test
    void update_existing_updatesEntity() throws RepositoryException {
        repo.add(p1);
        p1.setPrice(999);
        repo.update(p1);

        Product updated = repo.getById(p1.getId());
        assertEquals(999, updated.getPrice());
    }

    @Test
    void update_nonExisting_throws() {
        assertThrows(ObjectNotFoundException.class, () -> repo.update(p1));
    }

    @Test
    void update_invalidEntity_throws() throws RepositoryException {
        repo.add(p1);
        p1.setPrice(-5); // invalid
        assertThrows(ProductValidationException.class, () -> repo.update(p1));
    }

    @Test
    void getAll_returnsAllEntities() throws RepositoryException {
        repo.add(p1);
        repo.add(p2);

        List<Product> all = List.copyOf(repo.getAll());
        assertEquals(2, all.size());
        assertTrue(all.contains(p1));
        assertTrue(all.contains(p2));
    }

    @Test
    void clear_removesAllEntities() throws RepositoryException {
        repo.add(p1);
        repo.add(p2);
        repo.clear();
        assertTrue(repo.getAll().isEmpty());
    }
}

