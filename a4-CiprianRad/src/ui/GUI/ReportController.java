package ui.GUI;

import domain.entities.Order;
import domain.entities.Product;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import service.OrderService;
import service.ProductService;


import java.util.Map;
import java.util.stream.Collectors;

public class ReportController {
    private final OrderService orderService;
    private final ProductService productService;
    private final VBox view;
    private TextArea reportArea;

    private int currentReportId = 0;

    public ReportController(OrderService orderService, ProductService productService) {
        this.orderService = orderService;
        this.productService = productService;
        this.view = new VBox(10);
        this.view.setPadding(new Insets(10));
        initialize();
    }

    private void initialize() {
        reportArea = new TextArea();
        reportArea.setEditable(false);
        reportArea.setPrefHeight(400);
        reportArea.setStyle("-fx-font-family: 'monospaced';");

        Button btnReport1 = new Button("1. Sales by Category (Ordered Items)");
        btnReport1.setMaxWidth(Double.MAX_VALUE);
        btnReport1.setOnAction(e -> { currentReportId = 1; showSalesByCategoryReport(); });

        Button btnReport5 = new Button("2. Inventory by Category (Available Items)");
        btnReport5.setMaxWidth(Double.MAX_VALUE);
        btnReport5.setOnAction(e -> { currentReportId = 5; showInventoryByCategoryReport(); });

        Button btnReport2 = new Button("3. Profitable Months");
        btnReport2.setMaxWidth(Double.MAX_VALUE);
        btnReport2.setOnAction(e -> { currentReportId = 2; showMonthReport(); });

        Button btnReportProducts = new Button("4. Full Product List");
        btnReportProducts.setMaxWidth(Double.MAX_VALUE);
        btnReportProducts.setOnAction(e -> { currentReportId = 3; showProductListReport(); });

        Button btnReportOrders = new Button("5. Full Order List");
        btnReportOrders.setMaxWidth(Double.MAX_VALUE);
        btnReportOrders.setOnAction(e -> { currentReportId = 4; showOrderListReport(); });

        view.getChildren().addAll(
                new Label("Analytics"), btnReport1, btnReport5, btnReport2,
                new Label("Data Lists"), btnReportProducts, btnReportOrders,
                reportArea
        );
    }

    public void refreshData() {
        switch (currentReportId) {
            case 1: showSalesByCategoryReport(); break;
            case 2: showMonthReport(); break;
            case 3: showProductListReport(); break;
            case 4: showOrderListReport(); break;
            case 5: showInventoryByCategoryReport(); break; // Refreshes the new report
            default: reportArea.setText("Select a report to view updated data.");
        }
    }

    private void showSalesByCategoryReport() {
        StringBuilder sb = new StringBuilder("=== Sales per Category (From Orders) ===\n\n");
        orderService.getProductCountByCategory().forEach((cat, count) ->
                sb.append(String.format("Category: %-20s | Units Sold: %d\n", cat, count))
        );
        reportArea.setText(sb.toString());
    }

    private void showInventoryByCategoryReport() {
        StringBuilder sb = new StringBuilder("=== Inventory per Category (In Stock) ===\n\n");

        Map<String, Long> counts = productService.getAll().stream()
                .collect(Collectors.groupingBy(Product::getCategory, Collectors.counting()));

        counts.forEach((cat, count) ->
                sb.append(String.format("Category: %-20s | Items Available: %d\n", cat, count))
        );
        reportArea.setText(sb.toString());
    }

    private void showMonthReport() {
        StringBuilder sb = new StringBuilder("=== Profitable Months ===\n\n");
        orderService.getMonthsReport().forEach(line -> sb.append(line).append("\n"));
        reportArea.setText(sb.toString());
    }

    private void showProductListReport() {
        StringBuilder sb = new StringBuilder("=== Current Product List ===\n\n");
        sb.append(String.format("%-5s | %-20s | %-15s | %s\n", "ID", "Name", "Category", "Price"));
        sb.append("------------------------------------------------------------\n");
        for (Product p : productService.getAll()) {
            sb.append(String.format("%-5d | %-20s | %-15s | %d\n",
                    p.getId(), p.getName(), p.getCategory(), p.getPrice()));
        }
        reportArea.setText(sb.toString());
    }

    private void showOrderListReport() {
        StringBuilder sb = new StringBuilder("=== Current Order List ===\n\n");
        for (Order o : orderService.getAll()) {
            sb.append(String.format("Order ID: %d | Date: %s | Items: %d\n",
                    o.getId(), o.getDelivary_date(), o.getProducts().size()));
        }
        reportArea.setText(sb.toString());
    }

    public VBox getView() {
        return view;
    }
}


//public class ReportController {
//    private final OrderService orderService;
//    private final ProductService productService;
//    private final VBox view;
//    private TextArea reportArea;
//
//    // 0 = None, 1 = Category, 2 = Months, 3 = Products, 4 = Orders
//    private int currentReportId = 0;
//
//    public ReportController(OrderService orderService, ProductService productService) {
//        this.orderService = orderService;
//        this.productService = productService;
//        this.view = new VBox(10);
//        this.view.setPadding(new Insets(10));
//        initialize();
//    }
//
//    private void initialize() {
//        reportArea = new TextArea();
//        reportArea.setEditable(false);
//        reportArea.setPrefHeight(400);
//        reportArea.setStyle("-fx-font-family: 'monospaced';");
//
//        Button btnReport1 = new Button("1. Products by Category");
//        btnReport1.setMaxWidth(Double.MAX_VALUE);
//        btnReport1.setOnAction(e -> {
//            currentReportId = 1; // Remember this selection
//            showCategoryReport();
//        });
//
//        Button btnReport2 = new Button("2. Profitable Months");
//        btnReport2.setMaxWidth(Double.MAX_VALUE);
//        btnReport2.setOnAction(e -> {
//            currentReportId = 2;
//            showMonthReport();
//        });
//
//        Button btnReportProducts = new Button("3. Full Product List");
//        btnReportProducts.setMaxWidth(Double.MAX_VALUE);
//        btnReportProducts.setOnAction(e -> {
//            currentReportId = 3;
//            showProductListReport();
//        });
//
//        Button btnReportOrders = new Button("4. Full Order List");
//        btnReportOrders.setMaxWidth(Double.MAX_VALUE);
//        btnReportOrders.setOnAction(e -> {
//            currentReportId = 4;
//            showOrderListReport();
//        });
//
//        view.getChildren().addAll(
//                new Label("Analytics"), btnReport1, btnReport2,
//                new Label("Data Lists"), btnReportProducts, btnReportOrders,
//                reportArea
//        );
//    }
//
//    // UPDATED: Re-runs the active report to fetch fresh data
//    public void refreshData() {
//        switch (currentReportId) {
//            case 1:
//                showCategoryReport();
//                break;
//            case 2:
//                showMonthReport();
//                break;
//            case 3:
//                showProductListReport();
//                break;
//            case 4:
//                showOrderListReport();
//                break;
//            default:
//                reportArea.setText("Select a report to view updated data.");
//        }
//    }
//
//    private void showCategoryReport() {
//        StringBuilder sb = new StringBuilder("=== Products per Category ===\n\n");
//        orderService.getProductCountByCategory().forEach((cat, count) ->
//                sb.append(String.format("Category: %-15s | Count: %d\n", cat, count))
//        );
//        reportArea.setText(sb.toString());
//    }
//
//    private void showMonthReport() {
//        StringBuilder sb = new StringBuilder("=== Profitable Months ===\n\n");
//        orderService.getMonthsReport().forEach(line -> sb.append(line).append("\n"));
//        reportArea.setText(sb.toString());
//    }
//
//    private void showProductListReport() {
//        StringBuilder sb = new StringBuilder("=== Current Product List ===\n\n");
//        sb.append(String.format("%-5s | %-20s | %-15s | %s\n", "ID", "Name", "Category", "Price"));
//        sb.append("------------------------------------------------------------\n");
//
//        for (Product p : productService.getAll()) {
//            sb.append(String.format("%-5d | %-20s | %-15s | %d\n",
//                    p.getId(), p.getName(), p.getCategory(), p.getPrice()));
//        }
//        reportArea.setText(sb.toString());
//    }
//
//    private void showOrderListReport() {
//        StringBuilder sb = new StringBuilder("=== Current Order List ===\n\n");
//        for (Order o : orderService.getAll()) {
//            sb.append(String.format("Order ID: %d | Date: %s | Items: %d\n",
//                    o.getId(), o.getDelivary_date(), o.getProducts().size()));
//        }
//        reportArea.setText(sb.toString());
//    }
//
//    public VBox getView() {
//        return view;
//    }
//}

//public class ReportController {
//    private final OrderService orderService;
//    private final VBox view;
//    private TextArea reportArea;
//
//    public ReportController(OrderService orderService) {
//        this.orderService = orderService;
//        this.view = new VBox(10);
//        this.view.setPadding(new Insets(10));
//        initialize();
//    }
//
//    private void initialize() {
//        reportArea = new TextArea();
//        reportArea.setEditable(false);
//        reportArea.setPrefHeight(400);
//        // Monospaced font aligns columns nicely
//        reportArea.setStyle("-fx-font-family: 'monospaced';");
//
//        Button btnReport1 = new Button("1. Products by Category");
//        btnReport1.setMaxWidth(Double.MAX_VALUE);
//        btnReport1.setOnAction(e -> showCategoryReport());
//
//        Button btnReport2 = new Button("2. Profitable Months");
//        btnReport2.setMaxWidth(Double.MAX_VALUE);
//        btnReport2.setOnAction(e -> showMonthReport());
//
//        Button btnReport3 = new Button("3. Product Profitability");
//        btnReport3.setMaxWidth(Double.MAX_VALUE);
//        btnReport3.setOnAction(e -> showProfitReport());
//
//        view.getChildren().addAll(btnReport1, btnReport2, btnReport3, reportArea);
//    }
//
//    private void showCategoryReport() {
//        StringBuilder sb = new StringBuilder("=== Products per Category ===\n\n");
//        orderService.getProductCountByCategory().forEach((cat, count) ->
//                sb.append(String.format("Category: %-15s | Count: %d\n", cat, count))
//        );
//        reportArea.setText(sb.toString());
//    }
//
//    private void showMonthReport() {
//        StringBuilder sb = new StringBuilder("=== Profitable Months ===\n\n");
//        orderService.getMonthsReport().forEach(line -> sb.append(line).append("\n"));
//        reportArea.setText(sb.toString());
//    }
//
//    private void showProfitReport() {
//        StringBuilder sb = new StringBuilder("=== Product Profitability ===\n\n");
//        orderService.getProductProfitReport().forEach(line -> sb.append(line).append("\n"));
//        reportArea.setText(sb.toString());
//    }
//
//    public VBox getView() {
//        return view;
//    }
//}