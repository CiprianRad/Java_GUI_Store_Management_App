package repositoryTest.factories.SQL;

import domain.entities.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.factories.SQL.OrderSQLFactory;

import java.sql.ResultSet;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderSQLFactoryTest {

    @Mock
    private ResultSet resultSet;

    @Test
    void testFromResultSet_ValidData() throws Exception {
        // Arrange
        long currentTime = System.currentTimeMillis();
        when(resultSet.getInt("id")).thenReturn(500);
        when(resultSet.getLong("delivery_date")).thenReturn(currentTime);

        OrderSQLFactory factory = new OrderSQLFactory();

        // Act
        Order order = factory.fromResultSet(resultSet);

        // Assert
        assertNotNull(order);
        assertEquals(500, order.getId());
        assertEquals(new Date(currentTime).toString(), order.getDelivary_date().toString());

        // Per your implementation, OrderSQLFactory clears the product list immediately after creation
        assertNotNull(order.getProducts());
        assertTrue(order.getProducts().isEmpty(), "Products list should be empty (lazy loaded later)");
    }
}