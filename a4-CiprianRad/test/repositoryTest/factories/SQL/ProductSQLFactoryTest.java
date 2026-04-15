package repositoryTest.factories.SQL;

import domain.entities.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.factories.SQL.ProductSQLFactory;

import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductSQLFactoryTest {

    @Mock
    private ResultSet resultSet;

    @Test
    void testFromResultSet_ValidData() throws Exception {

        when(resultSet.getInt("id")).thenReturn(101);
        when(resultSet.getString("name")).thenReturn("Gaming Mouse");
        when(resultSet.getString("category")).thenReturn("Peripherals");
        when(resultSet.getInt("price")).thenReturn(50);

        ProductSQLFactory factory = new ProductSQLFactory();


        Product product = factory.fromResultSet(resultSet);


        assertNotNull(product);
        assertEquals(101, product.getId());
        assertEquals("Gaming Mouse", product.getName());
        assertEquals("Peripherals", product.getCategory());
        assertEquals(50, product.getPrice());
    }

    @Test
    void testFromResultSet_ThrowsException_WhenResultSetNull() {
        ProductSQLFactory factory = new ProductSQLFactory();
        assertThrows(Exception.class, () -> factory.fromResultSet(null));
    }
}