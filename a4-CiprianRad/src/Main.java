import domain.entities.Order;
import domain.validators.OrderValidator;
import domain.entities.Product;
import domain.validators.ProductValidator;
import javafx.application.Application;
import repository.factories.JSON.OrderJSONFactory;
import repository.factories.JSON.ProductJSONFactory;
import repository.factories.NOSQL.OrderMongoFactory;
import repository.factories.NOSQL.ProductMongoFactory;
import repository.factories.SQL.OrderSQLFactory;
import repository.factories.SQL.ProductSQLFactory;
import repository.factories.XML.OrderXMLFactory;
import repository.factories.XML.ProductXMLFactory;
import repository.factories.text.OrderFactory;
import repository.factories.text.ProductFactory;
import repository.repositories.*;
import repository.repositories.DB.seeder.DataBaseSeeder;
import repository.repositories.DB.NOSQL.NOSQLRepository;
import repository.repositories.DB.SQL.SQLRepository;
import repository.repositories.DB.hibernate.HibernateRepository;
import repository.repositories.JSON.JSONFileRepository;
import repository.repositories.XML.XMLFileRepository;
import repository.repositories.binary.BinaryFileRepository;
import repository.repositories.interfaces.IRepository;
import repository.repositories.text.TextFileRepository;
import service.OrderService;
import service.ProductService;
import ui.GUI.GUI;
import utils.Settings;
import ui.CLI.CLI;

import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {
//    public static class Test {
//
//        static{
//            System.out.println("Static");
//        }
//
//        {
//            System.out.println("Non-static block");
//        }
//
//        public static void main(String[] args) {
//            Test t = new Test();
//            Test t2 = new Test();
//        }
//    }


    public static void main(String[] args) {
                System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", "warn");
                System.setProperty("org.slf4j.simpleLogger.log.org.mongodb.driver", "error");
                System.setProperty("org.slf4j.simpleLogger.log.org.hibernate", "error");

                java.util.logging.Logger.getLogger("org.mongodb.driver").setLevel(java.util.logging.Level.SEVERE);
                java.util.logging.Logger.getLogger("org.hibernate").setLevel(java.util.logging.Level.SEVERE);

                System.setProperty("org.jboss.logging.provider", "jdk");

                Logger.getLogger("org.hibernate").setLevel(Level.SEVERE);
                Logger.getLogger("org.hibernate.orm.deprecation").setLevel(Level.OFF);
                Logger.getLogger("org.hibernate.SQL").setLevel(Level.OFF);
                Logger.getLogger("org.hibernate.tool.hbm2ddl").setLevel(Level.OFF);
                Logger.getLogger("org.mongodb.driver").setLevel(Level.SEVERE);
                Logger.getLogger("org.mongodb").setLevel(Level.OFF);

                Settings settings = Settings.getInstance();
                String repoType = settings.getRepositoryType();

                System.out.println("Initializing application with Repository: " + repoType);

                IRepository<Product> productRepo;
                IRepository<Order> ordersRepo;

                try {
                    switch (repoType.toLowerCase()) {
                        case "memory" -> {
                            productRepo = new InMemoryRepository<>(new ProductValidator());
                            ordersRepo = new InMemoryRepository<>(new OrderValidator());
                        }
                        case "text" -> {
                            productRepo = new TextFileRepository<>(new ProductValidator(), Path.of(settings.getProductsPath()), new ProductFactory());
                            ordersRepo = new TextFileRepository<>(new OrderValidator(), Path.of(settings.getOrdersPath()), new OrderFactory());
                        }
                        case "binary" -> {
                            productRepo = new BinaryFileRepository<>(new ProductValidator(), Path.of(settings.getProductsPath()));
                            ordersRepo = new BinaryFileRepository<>(new OrderValidator(), Path.of(settings.getOrdersPath()));
                        }
                        case "xml" -> {
                            productRepo = new XMLFileRepository<>(new ProductValidator(), Path.of(settings.getProductsPath()), "product", new ProductXMLFactory());
                            ordersRepo = new XMLFileRepository<>(new OrderValidator(), Path.of(settings.getOrdersPath()), "order", new OrderXMLFactory());
                        }
                        case "json" -> {
                            productRepo = new JSONFileRepository<>(new ProductValidator(), new ProductJSONFactory(), Path.of(settings.getProductsPath()), "product");
                            ordersRepo = new JSONFileRepository<>(new OrderValidator(), new OrderJSONFactory(), Path.of(settings.getOrdersPath()), "order");
                        }
                        case "database", "sqlite", "sql" -> {
                            String dbPath = settings.getDatabasePath();
                            productRepo = new SQLRepository<>(dbPath, "products", new ProductSQLFactory(), new ProductValidator());
                            ordersRepo = new SQLRepository<>(dbPath, "orders", new OrderSQLFactory(), new OrderValidator());
                        }
                        case "hibernate" , "orm" -> {
                            productRepo = new HibernateRepository<>(Product.class, new ProductValidator());
                            ordersRepo = new HibernateRepository<>(Order.class, new OrderValidator());
                        }
                        case "nosql" , "mongodb" -> {
                            String conn = "PLACEHOLDER";
                            String db = "PLACEHOLDER";
                            productRepo = new NOSQLRepository<>(conn, db, "products",  new ProductMongoFactory(), new ProductValidator());
                            ordersRepo = new NOSQLRepository<>(conn, db, "orders",  new OrderMongoFactory(), new OrderValidator());
                        }
                        default -> throw new IllegalArgumentException("Invalid Repository Type in settings: " + repoType);
                    }
                } catch (Exception e) {
                    System.err.println("Critical Error initializing repositories: " + e.getMessage());
                    e.printStackTrace();
                    return;
                }
                ProductService productService = new ProductService(productRepo);
                OrderService orderService = new OrderService(ordersRepo);

                String type = Settings.getInstance().getRepositoryType();
                if (type.equalsIgnoreCase("database") || type.equalsIgnoreCase("hibernate") || type.equalsIgnoreCase("orm") || type.equalsIgnoreCase("nosql")) {
//                    productRepo.clear();
//                    ordersRepo.clear();
                    DataBaseSeeder seeder = new DataBaseSeeder(productRepo, ordersRepo);
                    seeder.seedData();
                }

                String appType = settings.getAppType();
                try  {
                    switch (appType.toLowerCase()) {
                        case "gui" -> {
                            System.out.println("Initializing GUI");
                            GUI gui = new GUI();
                            gui.setServices(productService, orderService);
                            Application.launch(GUI.class);
                        }
                        case "cli" -> {
                            System.out.println("Initializing CLI");
                            CLI cli = new CLI(orderService, productService);
                            cli.start();
                        }
                        default -> {throw new IllegalArgumentException("Invalid AppType in settings: " + appType);}
                    }
                } catch (Exception e) {
                    System.err.println("Critical Error initializing repositories: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }

