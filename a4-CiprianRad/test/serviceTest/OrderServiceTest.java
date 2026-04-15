package serviceTest;


import domain.entities.Order;
import domain.entities.Product;
import org.junit.jupiter.api.*;

import repository.repositories.InMemoryRepository;
import repository.repositories.interfaces.IRepository;
import repository.exceptions.ObjectNotFoundException;
import service.OrderService;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {

    private OrderService service;
    private IRepository<Order> repo;
    private SimpleDateFormat dateFormat;

    @BeforeEach
    void setUp() throws Exception {
        repo = new InMemoryRepository<>(order -> {
        });
        service = new OrderService(repo);
        dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    }

    @Test
    void save_shouldAddOrder() throws Exception {
        Product p1 = new Product(1, "Electronics", "Laptop", 3000);
        Product p2 = new Product(2, "Books", "Clean Code", 100);
        Date date = dateFormat.parse("2025-11-12");

        Order order = new Order(1, List.of(p1, p2), date);
        service.save(order);

        Order stored = service.getById(1);
        assertNotNull(stored);
        assertEquals(2, stored.getProducts().size());
        assertEquals(date, stored.getDelivary_date());
    }

    @Test
    void delete_shouldRemoveOrder() throws Exception {
        Product p = new Product(1, "Electronics", "Laptop", 3000);
        Order order = new Order(1, List.of(p), dateFormat.parse("2025-11-12"));
        service.save(order);

        service.delete(1);

        assertThrows(ObjectNotFoundException.class, () -> service.getById(1));
        assertTrue(service.getAll().isEmpty());
    }

    @Test
    void update_shouldModifyExistingOrder() throws Exception {
        Product p1 = new Product(1, "Electronics", "Laptop", 3000);
        Product p2 = new Product(2, "Books", "Clean Code", 100);
        Date date = dateFormat.parse("2025-11-12");
        Order order = new Order(1, List.of(p1), date);

        service.save(order);

        Order updated = new Order(1, List.of(p1, p2), date);
        service.update(updated);

        Order stored = service.getById(1);
        assertEquals(2, stored.getProducts().size());
        assertTrue(stored.getProducts().contains(p2));
    }

    @Test
    void getAll_shouldReturnAllOrders() throws Exception {
        Product p1 = new Product(1, "Electronics", "Laptop", 3000);
        Product p2 = new Product(2, "Books", "Clean Code", 100);
        Date date = dateFormat.parse("2025-11-12");

        Order o1 = new Order(1, List.of(p1), date);
        Order o2 = new Order(2, List.of(p2), date);

        service.save(o1);
        service.save(o2);

        List<Order> all = service.getAll();
        assertEquals(2, all.size());
        assertTrue(all.contains(o1));
        assertTrue(all.contains(o2));
    }

    @Test
    void getById_shouldReturnCorrectOrder() throws Exception {
        Product p1 = new Product(1, "Electronics", "Laptop", 3000);
        Product p2 = new Product(2, "Books", "Clean Code", 100);
        Date date = dateFormat.parse("2025-11-12");

        Order o1 = new Order(1, List.of(p1), date);
        Order o2 = new Order(2, List.of(p2), date);

        service.save(o1);
        service.save(o2);

        Order stored = service.getById(2);
        assertNotNull(stored);
        assertEquals(2, stored.getId() + stored.getProducts().get(0).getId() - 2); // just to verify object
        assertEquals("Clean Code", stored.getProducts().get(0).getName());
    }

    @Test
    void getRepository_shouldReturnRepository() {
        assertEquals(repo, service.getRepository());
    }

    @Test
    void testGetProductCountByCategory() throws Exception {
        // Arrange
        // Order 1: 2 Electronics
        Product p1 = new Product(1, "Electronics", "Laptop", 1000);
        Product p2 = new Product(2, "Electronics", "Mouse", 50);
        // Order 2: 1 Book
        Product p3 = new Product(3, "Books", "Java Guide", 50);

        Order o1 = new Order(10, List.of(p1, p2), new Date());
        Order o2 = new Order(11, List.of(p3), new Date());

        service.save(o1);
        service.save(o2);

        // Act
        Map<String, Long> report = service.getProductCountByCategory();

        // Assert
        assertEquals(2, report.size());
        assertEquals(2L, report.get("Electronics"));
        assertEquals(1L, report.get("Books"));

        // Verify Sorting (Descending by count): Electronics (2) should be first
        String firstKey = report.keySet().iterator().next();
        assertEquals("Electronics", firstKey);
    }

    @Test
    void testGetMonthsReport() throws Exception {
        // Arrange
        Product p1 = new Product(1, "Misc", "Item", 100);

        // Order in JANUARY (Total 100)
        Date janDate = dateFormat.parse("2025-01-15");
        Order o1 = new Order(1, List.of(p1), janDate);

        // Order in MARCH (Total 500)
        Product expensive = new Product(2, "Misc", "Expensive", 500);
        Date marDate = dateFormat.parse("2025-03-20");
        Order o2 = new Order(2, List.of(expensive), marDate);

        service.save(o1);
        service.save(o2);

        // Act
        List<String> report = service.getMonthsReport();

        // Assert
        assertEquals(2, report.size());

        // Expected Sorting: Highest Revenue First.
        // March ($500) should be index 0, January ($100) index 1.
        assertTrue(report.get(0).contains("MARCH"), "Highest revenue month should be first");
        assertTrue(report.get(0).contains("500.00"));

        assertTrue(report.get(1).contains("JANUARY"));
        assertTrue(report.get(1).contains("100.00"));
    }

    @Test
    void testGetProductProfitReport() throws Exception {
        // Arrange
        // Laptop sold twice (Total 2000)
        Product laptop1 = new Product(1, "Tech", "Laptop", 1000);
        Product laptop2 = new Product(1, "Tech", "Laptop", 1000); // Same name/price

        // Mouse sold once (Total 50)
        Product mouse = new Product(2, "Tech", "Mouse", 50);

        Order o1 = new Order(1, List.of(laptop1, mouse), new Date());
        Order o2 = new Order(2, List.of(laptop2), new Date());

        service.save(o1);
        service.save(o2);

        // Act
        List<String> report = service.getProductProfitReport();

        // Assert
        assertEquals(2, report.size());

        // Verify content and sorting (Highest profit first)
        // Laptop profit = 2000
        assertTrue(report.get(0).contains("Laptop"));
        assertTrue(report.get(0).contains("2000.00"));

        // Mouse profit = 50
        assertTrue(report.get(1).contains("Mouse"));
        assertTrue(report.get(1).contains("50.00"));
    }
}
