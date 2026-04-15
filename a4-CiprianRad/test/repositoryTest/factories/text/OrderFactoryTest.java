package repositoryTest.factories.text;

import domain.entities.Order;
import domain.entities.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.factories.text.OrderFactory;
import repository.exceptions.RepositoryException;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderFactoryTest {

    private OrderFactory factory;
    private SimpleDateFormat df;

    @BeforeEach
    void setUp() {
        factory = new OrderFactory();
        df = new SimpleDateFormat("yyyy-MM-dd");
    }

    @Test
    void toLine_and_fromTokens_roundTrip() throws Exception {
        Product p1 = new Product(1, "Electronics", "Phone", 800);
        Product p2 = new Product(2, "Kitchen", "Toaster", 200);
        Date date = df.parse("2025-11-11");

        Order original = new Order(10, List.of(p1, p2), date);
        String line = factory.toLine(original);

        String[] tokens = line.split(";", 3);
        Order parsed = factory.fromTokens(tokens);

        assertEquals(original.getId(), parsed.getId());
        assertEquals(original.getProducts().size(), parsed.getProducts().size());
        assertEquals(original.getProducts().get(0).getName(), parsed.getProducts().get(0).getName());
        assertEquals(df.format(original.getDelivary_date()), df.format(parsed.getDelivary_date()));
    }

    @Test
    void fromTokens_invalidNumberOfTokens_throws() {
        String[] tokens = {"10", "2025-11-11"};
        assertThrows(RepositoryException.class, () -> factory.fromTokens(tokens));
    }

    @Test
    void fromTokens_invalidDateFormat_throws() {
        Product p = new Product(1, "Electronics", "Phone", 800);
        String productData = p.getId() + "ф" + p.getCategory() + "ф" + p.getName() + "ф" + p.getPrice();
        String[] tokens = {"10", "bad-date", productData};

        assertThrows(RepositoryException.class, () -> factory.fromTokens(tokens));
    }

    @Test
    void safe_replacesNewlinesAndTrims() {
        String result = factory.safe("  Hello\nWorld ");
        assertEquals("Hello World", result);
    }

}
