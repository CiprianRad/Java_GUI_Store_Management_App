package repositoryTest.repositories.DBSeeder;

import domain.entities.Order;
import domain.entities.Product;
import org.junit.jupiter.api.Test;
import repository.repositories.DB.seeder.DataBaseSeeder;
import repository.repositories.interfaces.IRepository;

import java.util.Collections;

import static org.mockito.Mockito.*;

class DataBaseSeederTest {

    @Test
    void testSeedingTriggersRepositoryAdds() {
        // Arrange
        IRepository<Product> prodRepo = mock(IRepository.class);
        IRepository<Order> orderRepo = mock(IRepository.class);

        // Return empty list so seeding starts
        when(prodRepo.getAll()).thenReturn(Collections.emptyList());

        DataBaseSeeder seeder = new DataBaseSeeder(prodRepo, orderRepo);

        // Act
        seeder.seedData();

        // Assert
        // Verify 100 products were added
        verify(prodRepo, times(100)).add(any(Product.class));
        // Verify 100 orders were added
        verify(orderRepo, times(100)).add(any(Order.class));
    }

    @Test
    void testSeedingSkipsIfNotEmpty() {
        // Arrange
        IRepository<Product> prodRepo = mock(IRepository.class);
        IRepository<Order> orderRepo = mock(IRepository.class);

        // Return non-empty list
        when(prodRepo.getAll()).thenReturn(Collections.singletonList(new Product()));

        DataBaseSeeder seeder = new DataBaseSeeder(prodRepo, orderRepo);

        // Act
        seeder.seedData();

        // Assert
        verify(prodRepo, never()).add(any(Product.class));
    }
}