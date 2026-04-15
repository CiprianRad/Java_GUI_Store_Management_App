package ui.CLI;

import domain.entities.Order;
import domain.entities.Product;
import domain.exceptions.ProductValidationException;
import repository.exceptions.DuplicateIdException;
import repository.exceptions.NegativeIdException;
import repository.exceptions.ObjectNotFoundException;
import repository.exceptions.RepositoryException;
import service.OrderService;
import service.ProductService;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class CLI {
    private final OrderService orderService;
    private final ProductService productService;
    private final Scanner scanner;

    public CLI(OrderService orderService, ProductService productService) {
        this.orderService = orderService;
        this.productService = productService;
        this.scanner = new Scanner(System.in);
    }

    private int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }

    public void start() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== Welcome to the Store Management System ===");
            System.out.println("1. Manage Products");
            System.out.println("2. Manage Orders");
            System.out.println("3. View Reports");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            int choice = getIntInput();
            switch (choice) {
                case 1 -> productMenu();
                case 2 -> orderMenu();
                case 3 -> reportsMenu();
                case 0 -> running = false;
                default -> System.out.println("Invalid option!");
            }
        }
        System.out.println("Goodbye!");
    }

    private void productMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=== Product Menu ===");
            System.out.println("1. Add a Product");
            System.out.println("2. View All Products");
            System.out.println("3. Update a Product");
            System.out.println("4. Delete a Product");
            System.out.println("5. Get a Product by ID");
            System.out.println("0. Back");
            System.out.print("Choose an option: ");

            int choice = getIntInput();
            switch (choice) {
                case 1 -> addProduct();
                case 2 -> viewAllProducts();
                case 3 -> updateProduct();
                case 4 -> deleteProduct();
                case 5 -> getProductById();
                case 0 -> back = true;
                default -> System.out.println("Invalid option!");
            }
        }
    }

    private void addProduct() {
        System.out.print("Enter product category: ");
        String category = scanner.nextLine();

        System.out.print("Enter product name: ");
        String name = scanner.nextLine();

        System.out.print("Enter product price: ");
        int price = getIntInput();

        try {
            Product product = new Product(category, name, price);
            productService.save(product);
            System.out.println("Product added successfully!");
        } catch (RepositoryException e) {
            System.out.println("Error adding product: " + e.getMessage());
        } catch (ProductValidationException e) {
            System.out.println("Invalid product attributes" + e.getMessage());
        }
    }

    private void viewAllProducts() {
        List<Product> products = productService.getAll();
        if (products.isEmpty()) {
            System.out.println("No products found.");
        } else {
            products.forEach(System.out::println);
        }
    }

    private void updateProduct() {
        System.out.print("Enter Product ID to update: ");
        int id = getIntInput();
        try {
        Product existing = productService.getById(id);
//        if (existing == null) {
//            System.out.println("Product not found!");
//            return;
//        }

        System.out.print("Enter new category (current: " + existing.getCategory() + "): ");
        String category = scanner.nextLine();
        System.out.print("Enter new name (current: " + existing.getName() + "): ");
        String name = scanner.nextLine();
        System.out.print("Enter new price (current: " + existing.getPrice() + "): ");
        String priceInput = scanner.nextLine();

        if (!category.isEmpty()) existing.setCategory(category);
        if (!name.isEmpty()) existing.setName(name);
        if (!priceInput.isEmpty()) {
            try {
                existing.setPrice(Integer.parseInt(priceInput));
            } catch (NumberFormatException e) {
                System.out.println("Invalid price. Keeping old value.");
            }
        }

        productService.update(existing);
        System.out.println("Product updated successfully!");
    }catch (ObjectNotFoundException e) {
            System.out.println("Product not found!");
        }
    }

    private void deleteProduct() {
        System.out.print("Enter Product ID to delete: ");
        int id = getIntInput();
        try {
            productService.delete(id);
            System.out.println("Product deleted successfully!");
        } catch (NegativeIdException e) {
            System.out.println("Id cannot be negative " + e.getMessage());
        } catch (ObjectNotFoundException e) {
          System.out.println("Product not found!");
        } catch (RepositoryException e) {
            System.out.println("Error removing product: " + e.getMessage());
        }
        }

    private void getProductById() {
        System.out.print("Enter Product ID: ");
        int id = getIntInput();

        try {
        Product product = productService.getById(id);}
        catch (ObjectNotFoundException e) {
            System.out.println("Product not found!");
        } catch (RepositoryException e) {
            System.out.println("Error retrieving product: " + e.getMessage());
        }
//        if (product != null) {
//            System.out.println(product);
//        } else {
//            System.out.println("Product not found!");
//        }
    }


    private void orderMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=== Order Menu ===");
            System.out.println("1. Add an Order");
            System.out.println("2. View All Orders");
            System.out.println("3. Update an Order");
            System.out.println("4. Delete an Order");
            System.out.println("5. Get an Order by ID");
            System.out.println("0. Back");
            System.out.print("Choose an option: ");

            int choice = getIntInput();
            switch (choice) {
                case 1 -> addOrder();
                case 2 -> viewAllOrders();
                case 3 -> updateOrder();
                case 4 -> deleteOrder();
                case 5 -> getOrderById();
                case 0 -> back = true;
                default -> System.out.println("Invalid option!");
            }
        }
    }

    private void addOrder() {
        System.out.println("Enter product IDs (comma-separated): ");
        String idsLine = scanner.nextLine();
        String[] ids = idsLine.split(",");

        List<Product> products = new ArrayList<>();
        for (String idStr : ids) {
            try {
                int id = Integer.parseInt(idStr.trim());
                try{
                    Product product = productService.getById(id);
                    products.add(product);
                } catch (ObjectNotFoundException e) {
                    System.out.println("Product not found!");
                } catch (RepositoryException e) {
                    System.out.println("Error retrieving product: " + e.getMessage());
                }
//                if (product != null) {
//                    products.add(product);
//                } else {
//                    System.out.println("No product found with ID: " + id);
//                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid product ID: " + idStr);
            } catch (NegativeIdException e) {
                System.out.println("Id cannot be negative " + e.getMessage());
            }
        }

        if (products.isEmpty()) {
            System.out.println("Order must have at least one valid product!");
            return;
        }

        System.out.print("Enter delivery date (yyyy-MM-dd): ");
        String dateStr = scanner.nextLine();
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd").parse(dateStr);
            Order order = new Order(products, date);
            orderService.save(order);
            System.out.println("Order added successfully!");
        } catch (ParseException e) {
            System.out.println("Invalid date format. Please use yyyy-MM-dd.");
        } catch (DuplicateIdException e) {
            System.out.println("Order with this id already exists: " + e.getMessage());
        } catch (RepositoryException e) {
            System.out.println("Error adding order: " + e.getMessage());
        }
    }

    private void viewAllOrders() {
        List<Order> orders = orderService.getAll();
        if (orders.isEmpty()) {
            System.out.println("No orders found.");
        } else {
            orders.forEach(System.out::println);
        }
    }

    private void updateOrder() {
        System.out.print("Enter Order ID to update: ");
        int id = getIntInput();
        try {
        Order existing = orderService.getById(id);
//        if (existing == null) {
//            System.out.println("Order not found!");
//            return;
//        }

        System.out.print("Enter new product IDs (comma-separated, leave blank to keep current): ");
        String idsLine = scanner.nextLine();
        if (!idsLine.isEmpty()) {
            List<Product> newProducts = new ArrayList<>();
            for (String idStr : idsLine.split(",")) {
                try {
                    int pid = Integer.parseInt(idStr.trim());
                    try {
                        Product product = productService.getById(pid);
                        newProducts.add(product);
                    } catch (ObjectNotFoundException e) {
                        System.out.println("Product not found! " + idStr);
                    }
//                    if (product != null) {
//                        newProducts.add(product);
//                    } else {
//                        System.out.println("No product found with ID " + pid);
//                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid product ID: " + idStr);
                }
            }
            if (!newProducts.isEmpty()) existing.setProducts(newProducts);
        }

        System.out.print("Enter new delivery date (yyyy-MM-dd, leave blank to keep): ");
        String dateStr = scanner.nextLine();
        if (!dateStr.isEmpty()) {
            try {
                Date date = new SimpleDateFormat("yyyy-MM-dd").parse(dateStr);
                existing.setDelivary_date(date);
            } catch (ParseException e) {
                System.out.println("Invalid date format. Keeping old date.");
            }
        }

        orderService.update(existing);
        System.out.println("Order updated successfully!");
    } catch( ObjectNotFoundException e) {
            System.out.println("Order not found!");
        }
    }

    private void deleteOrder() {
        System.out.print("Enter Order ID to delete: ");
        int id = getIntInput();
        try {
            orderService.delete(id);
            System.out.println("Order deleted successfully!");
        } catch (NegativeIdException e) {
            System.out.println("Id cannot be negative: " + e.getMessage());
        } catch (ObjectNotFoundException e) {
            System.out.println("Order not found!");
        } catch (RepositoryException e) {
            System.out.println("Error removing order: " + e.getMessage());
        }
    }

    private void getOrderById() {
        System.out.print("Enter Order ID: ");
        int id = getIntInput();

        try{
        Order order = orderService.getById(id);
        } catch (ObjectNotFoundException e) {
            System.out.println("Order not found!");
        } catch (RepositoryException e) {
            System.out.println("Error retrieving order: " + e.getMessage());
        }
//        if (order != null) {
//            System.out.println(order);
//        } else {
//            System.out.println("Order not found!");
//        }
    }

    private void reportsMenu() {
        System.out.println("\n=== Reports ===");

        System.out.println("\n--- 1. Products per Category (Descending) ---");
        Map<String, Long> catReport = orderService.getProductCountByCategory();
        if(catReport.isEmpty()) System.out.println("No data available.");
        catReport.forEach((cat, count) -> System.out.println("Category: " + cat + " - Count: " + count));

        System.out.println("\n--- 2. Most Profitable Months ---");
        List<String> monthReport = orderService.getMonthsReport();
        if(monthReport.isEmpty()) System.out.println("No data available.");
        monthReport.forEach(System.out::println);

        System.out.println("\n--- 3. Product Profitability (Descending) ---");
        List<String> profitReport = orderService.getProductProfitReport();
        if(profitReport.isEmpty()) System.out.println("No data available.");
        profitReport.forEach(System.out::println);

        System.out.println("\nPress Enter to return...");
        scanner.nextLine();
    }
}
