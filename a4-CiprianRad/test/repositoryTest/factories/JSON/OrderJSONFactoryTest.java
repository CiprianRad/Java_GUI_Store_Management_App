package repositoryTest.factories.JSON;

import domain.entities.Order;
import domain.entities.Product;
import domain.exceptions.IllegalOrderException;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.factories.JSON.OrderJSONFactory;
import repository.factories.JSON.ProductJSONFactory;
import repository.exceptions.RepositoryException;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderJSONFactoryTest {

    private OrderJSONFactory factory;
    private ProductJSONFactory productFactory;
    private SimpleDateFormat dateFormat;

    @BeforeEach
    void setUp() {
        factory = new OrderJSONFactory();
        productFactory = new ProductJSONFactory();
        dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    }

    @Test
    void order_toJSON_and_fromJSON_roundTrip() throws Exception {
        Product p1 = new Product(1, "Electronics", "Laptop", 3000);
        Product p2 = new Product(2, "Electronics", "Mouse", 50);
        Date date = dateFormat.parse("2025-11-11");
        Order order = new Order(1, List.of(p1, p2), date);

        JSONObject json = factory.toJSON(order);
        assertEquals(1, json.get("id"));
        assertEquals("2025-11-11", json.get("delivery_date"));

        JSONArray productsArray = (JSONArray) json.get("products");
        assertEquals(2, productsArray.size());

        Order deserialized = factory.fromJSON(json);
        assertEquals(order.getId(), deserialized.getId());
        assertEquals(order.getProducts().size(), deserialized.getProducts().size());
        assertEquals(order.getDelivary_date(), deserialized.getDelivary_date());
    }

    @Test
    void order_fromJSON_emptyProducts_throws() throws Exception {
        JSONObject json = new JSONObject();
        json.put("id", 1L);
        json.put("delivery_date", "2025-11-11");
        json.put("products", new JSONArray()); // empty list

        assertThrows(IllegalOrderException.class, () -> factory.fromJSON(json));
    }

    @Test
    void order_fromJSON_nullProducts_throws() throws Exception {
        JSONObject json = new JSONObject();
        json.put("id", 1L);
        json.put("delivery_date", "2025-11-11");
        // no "products" key

        assertThrows(IllegalOrderException.class, () -> factory.fromJSON(json));
    }

    @Test
    void order_fromJSON_invalidDate_throws() throws Exception {
        Product p = new Product(1, "Electronics", "Laptop", 3000);

        JSONObject json = new JSONObject();
        json.put("id", 1L);
        json.put("delivery_date", "invalid-date");

        JSONArray products = new JSONArray();
        products.add(productFactory.toJSON(p));
        json.put("products", products);

        assertThrows(RepositoryException.class, () -> factory.fromJSON(json));
    }

    @Test
    void order_fromJSON_invalidProduct_throws() {
        JSONObject json = new JSONObject();
        json.put("id", 1L);
        json.put("delivery_date", "2025-11-11");

        JSONArray products = new JSONArray();
        JSONObject invalidProduct = new JSONObject();
        invalidProduct.put("id", 1L);
        invalidProduct.put("category", "");
        invalidProduct.put("name", "Laptop");
        invalidProduct.put("price", 3000L);
        products.add(invalidProduct);

        json.put("products", products);

        assertThrows(IllegalOrderException.class, () -> factory.fromJSON(json));
    }
}
