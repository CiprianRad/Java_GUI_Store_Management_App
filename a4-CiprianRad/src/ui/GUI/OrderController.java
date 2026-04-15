package ui.GUI;

import domain.entities.Order;
import domain.entities.Product;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import service.OrderService;
import service.ProductService;
import javafx.scene.layout.Region;

import java.util.List;
import java.util.Date;
import java.time.LocalDate;



import javafx.scene.control.*;


public class OrderController {
    private final OrderService orderService;
    private final ProductService productService;
    private final VBox view;

    private TableView<Order> orderTable;
    private ListView<Product> productListView;
    private ObservableList<Order> orderList;
    private TextField searchIdField;
    private DatePicker datePicker;

    public OrderController(OrderService orderService, ProductService productService) {
        this.orderService = orderService;
        this.productService = productService;
        this.view = new VBox(10);
        this.view.setPadding(new Insets(10));
        initialize();
    }

    private void initialize() {
        HBox mainLayout = new HBox(20);
        VBox creationPane = new VBox(10);
        Label lblSelect = new Label("1. Select Products (Hold Ctrl/Cmd)");

        datePicker = new DatePicker();
        datePicker.setValue(LocalDate.now());

        productListView = new ListView<>();
        productListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        // Initial load
        refreshProductList();

        HBox actionButtons = new HBox(10);
        Button btnCreateOrder = new Button("Create New");
        btnCreateOrder.setOnAction(e -> createOrder());
        Button btnUpdateOrder = new Button("Update Selected");
        btnUpdateOrder.setOnAction(e -> updateOrder());
        actionButtons.getChildren().addAll(btnCreateOrder, btnUpdateOrder);
        creationPane.getChildren().addAll(lblSelect, productListView, actionButtons);

        VBox listPane = new VBox(10);
        HBox searchRow = new HBox(10);
        searchIdField = new TextField();
        searchIdField.setPromptText("ID");
        Button btnFind = new Button("Find");
        btnFind.setOnAction(e -> findOrder());
        Button btnClear = new Button("Clear");
        btnClear.setOnAction(e -> clearSelection());
        searchRow.getChildren().addAll(new Label("2. Existing Orders"), new Region(), searchIdField, btnFind, btnClear);

        orderTable = new TableView<>();
        orderList = FXCollections.observableArrayList(orderService.getAll());
        orderTable.setItems(orderList);

        TableColumn<Order, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Order, String> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getDelivary_date() != null ? cellData.getValue().getDelivary_date().toString() : "N/A"
        ));

        TableColumn<Order, Integer> colCount = new TableColumn<>("Items");
        colCount.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getProducts().size()).asObject());

        orderTable.getColumns().addAll(colId, colDate, colCount);
        orderTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) syncProductListSelection(newVal);
        });

        Button btnDelete = new Button("Delete Selected");
        btnDelete.setStyle("-fx-background-color: #ffcccc;");
        btnDelete.setOnAction(e -> deleteOrder());

        listPane.getChildren().addAll(searchRow, orderTable, btnDelete);

        HBox.setHgrow(creationPane, Priority.SOMETIMES);
        HBox.setHgrow(listPane, Priority.ALWAYS);
        mainLayout.getChildren().addAll(creationPane, listPane);
        view.getChildren().addAll(new Label("Order Management"), mainLayout);
    }

    private void syncProductListSelection(Order order) {
        productListView.getSelectionModel().clearSelection();
        if (order.getProducts() == null) return;
        for (int i = 0; i < productListView.getItems().size(); i++) {
            Product listProd = productListView.getItems().get(i);
            for (Product orderProd : order.getProducts()) {
                if (listProd.getId() == orderProd.getId()) {
                    productListView.getSelectionModel().select(i);
                    break;
                }
            }
        }
    }

    private void createOrder() {
        try {
            List<Product> selected = productListView.getSelectionModel().getSelectedItems();
            if (selected.isEmpty()) throw new Exception("Select products first.");
            orderService.save(new Order(List.copyOf(selected), new Date()));
            refreshOrderList();
            clearSelection();
        } catch (Exception e) { showAlert("Error", e.getMessage()); }
    }

    private void updateOrder() {
        try {
            Order order = orderTable.getSelectionModel().getSelectedItem();
            List<Product> selected = productListView.getSelectionModel().getSelectedItems();
            if (order == null || selected.isEmpty()) throw new Exception("Select order and products.");
            order.setProducts(List.copyOf(selected));
            order.setDelivary_date(new Date());
            orderService.update(order);
            refreshOrderList();
            orderTable.refresh();
        } catch (Exception e) { showAlert("Error", e.getMessage()); }
    }

    private void deleteOrder() {
        try {
            Order order = orderTable.getSelectionModel().getSelectedItem();
            if (order == null) throw new Exception("Select order.");
            orderService.delete(order.getId());
            refreshOrderList();
            clearSelection();
        } catch (Exception e) { showAlert("Error", e.getMessage()); }
    }

    private void findOrder() {
        // Implementation for finding order by ID
        try {
            int id = Integer.parseInt(searchIdField.getText());
            Order o = orderService.getById(id);
            if (o != null) {
                orderTable.getSelectionModel().select(o);
                orderTable.scrollTo(o);
            }
        } catch (Exception e) {}
    }

    private void clearSelection() {
        orderTable.getSelectionModel().clearSelection();
        productListView.getSelectionModel().clearSelection();
        searchIdField.clear();
    }

    private void showAlert(String t, String m) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(t);
        a.setContentText(m);
        a.showAndWait();
    }

    public VBox getView() { return view; }

    // --- REFRESH METHODS ---
    public void refreshProductList() {
        if(productListView != null)
            productListView.getItems().setAll(productService.getAll());
    }

    public void refreshOrderList() {
        if(orderList != null)
            orderList.setAll(orderService.getAll());
    }

    public void refreshData() {
        refreshProductList();
        refreshOrderList();
    }
}

//public class OrderController {
//    private final OrderService orderService;
//    private final ProductService productService;
//    private final VBox view;
//
//    private TableView<Order> orderTable;
//    private ListView<Product> productListView;
//    private ObservableList<Order> orderList;
//    private TextField searchIdField;
//    private DatePicker datePicker;
//
//    public OrderController(OrderService orderService, ProductService productService) {
//        this.orderService = orderService;
//        this.productService = productService;
//        this.view = new VBox(10);
//        this.view.setPadding(new Insets(10));
//        initialize();
//    }
//
//    private void initialize() {
//        HBox mainLayout = new HBox(20);
//
//        VBox creationPane = new VBox(10);
//        Label lblSelect = new Label("1. Select Products (Hold Ctrl/Cmd)");
//
//        datePicker = new DatePicker();
//        datePicker.setMaxWidth(Double.MAX_VALUE);
//        datePicker.setValue(LocalDate.now());
//
//        productListView = new ListView<>();
//        productListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
//        refreshProductList();
//
//        HBox actionButtons = new HBox(10);
//        Button btnCreateOrder = new Button("Create New");
//        btnCreateOrder.setMaxWidth(Double.MAX_VALUE);
//        btnCreateOrder.setOnAction(e -> createOrder());
//        HBox.setHgrow(btnCreateOrder, Priority.ALWAYS);
//
//        Button btnUpdateOrder = new Button("Update Selected");
//        btnUpdateOrder.setMaxWidth(Double.MAX_VALUE);
//        btnUpdateOrder.setOnAction(e -> updateOrder());
//        HBox.setHgrow(btnUpdateOrder, Priority.ALWAYS);
//
//        actionButtons.getChildren().addAll(btnCreateOrder, btnUpdateOrder);
//
//        creationPane.getChildren().addAll(lblSelect, productListView, actionButtons);
//        HBox.setHgrow(creationPane, Priority.SOMETIMES);
//
//
//        VBox listPane = new VBox(10);
//
//        HBox searchRow = new HBox(10);
//        Label lblOrders = new Label("2. Existing Orders");
//        Region spacer = new Region();
//        HBox.setHgrow(spacer, Priority.ALWAYS);
//
//        searchIdField = new TextField();
//        searchIdField.setPromptText("ID");
//        searchIdField.setPrefWidth(60);
//
//        Button btnFind = new Button("Find");
//        btnFind.setOnAction(e -> findOrder());
//
//        Button btnClear = new Button("Clear");
//        btnClear.setOnAction(e -> clearSelection());
//
//        searchRow.getChildren().addAll(lblOrders, spacer, searchIdField, btnFind, btnClear);
//
//
//        orderTable = new TableView<>();
//        orderList = FXCollections.observableArrayList(orderService.getAll());
//        orderTable.setItems(orderList);
//
//        TableColumn<Order, Integer> colId = new TableColumn<>("ID");
//        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
//        colId.setMaxWidth(50);
//
//        TableColumn<Order, String> colDate = new TableColumn<>("Date");
//        colDate.setCellValueFactory(cellData -> {
//            if (cellData.getValue().getDelivary_date() != null) {
//                return new SimpleStringProperty(cellData.getValue().getDelivary_date().toString());
//            } else {
//                return new SimpleStringProperty("N/A");
//            }
//        });
//
//        TableColumn<Order, Integer> colCount = new TableColumn<>("Items");
//        colCount.setCellValueFactory(cellData ->
//                new SimpleIntegerProperty(cellData.getValue().getProducts().size()).asObject()
//        );
//
//        orderTable.getColumns().addAll(colId, colDate, colCount);
//
//        orderTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
//            if (newVal != null) {
//                syncProductListSelection(newVal);
//            }
//        });
//
//        Button btnDeleteOrder = new Button("Delete Selected Order");
//        btnDeleteOrder.setMaxWidth(Double.MAX_VALUE);
//        btnDeleteOrder.setStyle("-fx-background-color: #ffcccc;");
//        btnDeleteOrder.setOnAction(e -> deleteOrder());
//
//        listPane.getChildren().addAll(searchRow, orderTable, btnDeleteOrder);
//        HBox.setHgrow(listPane, Priority.ALWAYS);
//
//        mainLayout.getChildren().addAll(creationPane, listPane);
//        view.getChildren().addAll(new Label("Order Management"), mainLayout);
//        VBox.setVgrow(mainLayout, Priority.ALWAYS);
//    }
//
////    private void clearForm() {
////        orderTable.getSelectionModel().clearSelection();
////        productListView.getSelectionModel().clearSelection();
////        datePicker.setValue(LocalDate.now());
////    }
////
////
////    private Date getSelectedDate() {
////        if (datePicker.getValue() == null) return new Date();
////        return Date.from(datePicker.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant());
////    }
//
//    private void syncProductListSelection(Order order) {
//        productListView.getSelectionModel().clearSelection();
//        if (order.getProducts() == null) return;
//
//        for (int i = 0; i < productListView.getItems().size(); i++) {
//            Product listProd = productListView.getItems().get(i);
//            for (Product orderProd : order.getProducts()) {
//                if (listProd.getId() == orderProd.getId()) {
//                    productListView.getSelectionModel().select(i);
//                    break;
//                }
//            }
//        }
//    }
//
////    public void refreshProductList() {
////        productListView.setItems(FXCollections.observableArrayList(productService.getAll()));
////    }
////
////    public void refreshOrderList() {
////        orderList.setAll(orderService.getAll());
////    }
//
//    private void findOrder() {
//        try {
//            if (searchIdField.getText().isEmpty()) {
//                showAlert("Warning", "Enter an ID to find.");
//                return;
//            }
//            int id = Integer.parseInt(searchIdField.getText());
//            Order o = orderService.getById(id);
//            if (o != null) {
//                orderTable.getSelectionModel().select(o);
//                orderTable.scrollTo(o);
//            } else {
//                showAlert("Not Found", "Order with ID " + id + " not found.");
//                orderTable.getSelectionModel().clearSelection();
//            }
//        } catch (NumberFormatException e) {
//            showAlert("Error", "ID must be a number.");
//        } catch (Exception e) {
//            showAlert("Error", "Find failed: " + e.getMessage());
//        }
//    }
//
//    private void clearSelection() {
//        searchIdField.clear();
//        orderTable.getSelectionModel().clearSelection();
//        productListView.getSelectionModel().clearSelection();
//    }
//
//    private void createOrder() {
//        List<Product> selectedProducts = productListView.getSelectionModel().getSelectedItems();
//
//        if (selectedProducts.isEmpty()) {
//            showAlert("Error", "You must select at least one product to create an order.");
//            return;
//        }
//
//        try {
//            Order newOrder = new Order(List.copyOf(selectedProducts), new Date());
//            orderService.save(newOrder);
//            refreshOrderList();
//            clearSelection();
//            showAlert("Success", "Order created successfully!");
//        } catch (Exception e) {
//            showAlert("Error", "Failed to create order: " + e.getMessage());
//        }
//    }
//
////    private void createOrder() {
////        List<Product> selectedProducts = productListView.getSelectionModel().getSelectedItems();
////        if (selectedProducts.isEmpty()) {
////            showAlert("Error", "Select at least one product.");
////            return;
////        }
////
////        try {
////            Order newOrder = new Order(List.copyOf(selectedProducts), getSelectedDate());
////            orderService.save(newOrder);
////            refreshOrderList();
////            clearForm();
////            showAlert("Success", "Order created!");
////        } catch (Exception e) {
////            showAlert("Error", "Failed: " + e.getMessage());
////        }
////    }
//
//    private void updateOrder() {
//        Order selectedOrder = orderTable.getSelectionModel().getSelectedItem();
//        if (selectedOrder == null) {
//            showAlert("Warning", "Select an order from the table to update.");
//            return;
//        }
//
//        List<Product> selectedProducts = productListView.getSelectionModel().getSelectedItems();
//        if (selectedProducts.isEmpty()) {
//            showAlert("Error", "An order must have at least one product.");
//            return;
//        }
//
//        try {
//            selectedOrder.setProducts(List.copyOf(selectedProducts));
//            selectedOrder.setDelivary_date(new Date());
//
//            orderService.update(selectedOrder);
//
//            refreshOrderList();
//            orderTable.refresh();
//            clearSelection();
//            showAlert("Success", "Order updated!");
//        } catch (Exception e) {
//            showAlert("Error", "Update failed: " + e.getMessage());
//        }
//    }
//
////    private void updateOrder() {
////        Order selectedOrder = orderTable.getSelectionModel().getSelectedItem();
////        if (selectedOrder == null) {
////            showAlert("Warning", "Select an order to update.");
////            return;
////        }
////
////        List<Product> selectedProducts = productListView.getSelectionModel().getSelectedItems();
////        if (selectedProducts.isEmpty()) {
////            showAlert("Error", "Order must have at least one product.");
////            return;
////        }
////
////        if (datePicker.getValue() == null) {
////            showAlert("Error", "Please select a date.");
////            return;
////        }
////
////        try {
////            selectedOrder.setProducts(List.copyOf(selectedProducts));
////            selectedOrder.setDelivary_date(getSelectedDate());
////
////            orderService.update(selectedOrder);
////
////            refreshOrderList();
////            orderTable.refresh();
////            clearForm();
////            showAlert("Success", "Order updated!");
////        } catch (Exception e) {
////            showAlert("Error", "Update failed: " + e.getMessage());
////        }
////    }
//
//    private void deleteOrder() {
//        Order selected = orderTable.getSelectionModel().getSelectedItem();
//        if (selected == null) {
//            showAlert("Warning", "Select an order to delete.");
//            return;
//        }
//        try {
//            orderService.delete(selected.getId());
//            refreshOrderList();
//            clearSelection();
//        } catch (Exception e) {
//            showAlert("Error", "Delete failed: " + e.getMessage());
//        }
//    }
//
//    private void showAlert(String title, String message) {
//        Alert alert = new Alert(Alert.AlertType.INFORMATION);
//        alert.setTitle(title);
//        alert.setHeaderText(null);
//        alert.setContentText(message);
//        alert.showAndWait();
//    }
//
//    public VBox getView() {
//        return view;
//    }
//
//    public void refreshProductList() {
//        // Use setAll to update the existing list items instead of replacing the list
//        productListView.getItems().setAll(productService.getAll());
//    }
//
//    // 2. Make this method PUBLIC
//    public void refreshOrderList() {
//        orderList.setAll(orderService.getAll());
//    }
//
//    // 3. Add a Master Refresh method
//    public void refreshData() {
//        refreshProductList();
//        refreshOrderList();
//        // Reset inputs
//        searchIdField.clear();
//        datePicker.setValue(LocalDate.now());
//    }
//}