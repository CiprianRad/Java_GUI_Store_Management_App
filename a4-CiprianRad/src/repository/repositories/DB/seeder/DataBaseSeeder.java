package repository.repositories.DB.seeder;

import com.github.javafaker.Faker;
import domain.entities.Order;
import domain.entities.Product;
import repository.exceptions.RepositoryException;
import repository.repositories.interfaces.IRepository;

import java.util.*;
import java.util.concurrent.TimeUnit;

public class DataBaseSeeder {
    private final IRepository<Product> productRepo;
    private final IRepository<Order> orderRepo;
    private final Faker faker;
    private final Random random;

    public DataBaseSeeder(IRepository<Product> productRepo, IRepository<Order> orderRepo) {
        this.productRepo = productRepo;
        this.orderRepo = orderRepo;
        this.faker = new Faker();
        this.random = new Random();
    }

    public void seedData() {
        try {
            if (!productRepo.getAll().isEmpty()) {
                System.out.println("Database not empty. Skipping seeding.");
                return;
            }

            System.out.println("Generating 100 Random Products...");
            List<Product> generatedProducts = new ArrayList<>();

            for (int i = 0; i < 100; i++) {
                String name = faker.commerce().productName();
                String category = faker.commerce().department();

                double priceDouble = Double.parseDouble(faker.commerce().price(10, 500));
                int price = (int) priceDouble;

                Product p = new Product(category, name, price);

                productRepo.add(p);
                generatedProducts.add(p);
            }

            System.out.println("Generating Orders from those Products...");

            for (int i = 0; i < 100; i++) {
                Date date = faker.date().past(730, TimeUnit.DAYS);

                List<Product> orderItems = getRandomProducts(generatedProducts);
                Order o = new Order(orderItems, date);
                orderRepo.add(o);
            }

            System.out.println("Seeding Complete!");

        } catch (RepositoryException e) {
            System.err.println("Seeding failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private List<Product> getRandomProducts(List<Product> sourceList) {
        List<Product> copy = new ArrayList<>(sourceList);
        Collections.shuffle(copy);
        int itemsCount = random.nextInt(5) + 1;
        return copy.subList(0, itemsCount);
    }
}