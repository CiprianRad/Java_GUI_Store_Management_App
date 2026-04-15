package ui.GUI;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import service.OrderService;
import service.ProductService;


public class GUI extends Application {

    private static ProductService productService;
    private static OrderService orderService;

    public static void setServices(ProductService pService, OrderService oService) {
        productService = pService;
        orderService = oService;
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Store Management App");
        TabPane tabPane = new TabPane();

        ProductController pController = new ProductController(productService);
        OrderController oController = new OrderController(orderService, productService);
        ReportController rController = new ReportController(orderService, productService);

        Tab productsTab = new Tab("Products", pController.getView());
        Tab ordersTab = new Tab("Orders", oController.getView());
        Tab reportsTab = new Tab("Reports", rController.getView());

        productsTab.setClosable(false);
        ordersTab.setClosable(false);
        reportsTab.setClosable(false);

        tabPane.getTabs().addAll(productsTab, ordersTab, reportsTab);

        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab == ordersTab) {
                oController.refreshData();
            } else if (newTab == reportsTab) {
                rController.refreshData();
            } else if (newTab == productsTab) {
                pController.refreshData();
            }
        });

        BorderPane root = new BorderPane();
        root.setCenter(tabPane);

        Scene scene = new Scene(root, 800, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}

//public class GUI extends Application {
//
//    private static ProductService productService;
//    private static OrderService orderService;
//
//    public static void setServices(ProductService pService, OrderService oService) {
//        productService = pService;
//        orderService = oService;
//    }
//
//    @Override
//    public void start(Stage primaryStage) {
//        primaryStage.setTitle("Store Management App");
//        TabPane tabPane = new TabPane();
//
//        ProductController pController = new ProductController(productService);
//        OrderController oController = new OrderController(orderService, productService);
//        ReportController rController = new ReportController(orderService);
//
//        Tab productsTab = new Tab("Products", pController.getView());
//        Tab ordersTab = new Tab("Orders", oController.getView());
//        Tab reportsTab = new Tab("Reports", rController.getView());
//
//        reportsTab.setClosable(false);
//
//        tabPane.getTabs().add(reportsTab);
//
//        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
//            if (newTab == ordersTab) {
//                oController.refreshProductList();
//                oController.refreshOrderList();
//            }
//        });
//
//        productsTab.setClosable(false);
//        ordersTab.setClosable(false);
//
//        tabPane.getTabs().addAll(productsTab, ordersTab);
//
//        BorderPane root = new BorderPane();
//        root.setCenter(tabPane);
//
//        Scene scene = new Scene(root, 800, 600);
//        primaryStage.setScene(scene);
//        primaryStage.show();
//    }
//}
