package ui.GUI;

import domain.entities.Product;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import service.ProductService;

import java.util.Optional;
import javafx.scene.control.*;

public class ProductController {
    private final ProductService service;
    private final VBox view;

    private TableView<Product> table;
    private ObservableList<Product> productList;
    private TextField nameField, categoryField, priceField;
    private TextField idField;

    public ProductController(ProductService service) {
        this.service = service;
        this.view = new VBox(10);
        this.view.setPadding(new Insets(10));
        initialize();
    }

    private void initialize() {
        table = new TableView<>();
        productList = FXCollections.observableArrayList(service.getAll());
        table.setItems(productList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Product, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setMaxWidth(50);

        TableColumn<Product, String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Product, String> colCategory = new TableColumn<>("Category");
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<Product, Integer> colPrice = new TableColumn<>("Price");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));

        table.getColumns().addAll(colId, colName, colCategory, colPrice);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) fillForm(newVal);
        });

        HBox inputRow = new HBox(10);
        idField = new TextField();
        idField.setPromptText("ID");
        idField.setDisable(true);
        idField.setPrefWidth(50);

        nameField = new TextField();
        nameField.setPromptText("Name");
        HBox.setHgrow(nameField, Priority.ALWAYS);

        categoryField = new TextField();
        categoryField.setPromptText("Category");
        HBox.setHgrow(categoryField, Priority.ALWAYS);

        priceField = new TextField();
        priceField.setPromptText("Price");
        priceField.setPrefWidth(80);

        inputRow.getChildren().addAll(idField, nameField, categoryField, priceField);

        HBox buttonRow = new HBox(10);
        Button btnFind = new Button("Find");
        btnFind.setOnAction(e -> findProduct());

        Button btnAdd = new Button("Add");
        btnAdd.setOnAction(e -> addProduct());

        Button btnUpdate = new Button("Update");
        btnUpdate.setOnAction(e -> updateProduct());

        Button btnDelete = new Button("Delete");
        btnDelete.setStyle("-fx-background-color: #ffcccc; -fx-text-fill: darkred;");
        btnDelete.setOnAction(e -> deleteProduct());

        Button btnClear = new Button("Clear");
        btnClear.setOnAction(e -> clearForm());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        buttonRow.getChildren().addAll(btnFind, btnAdd, btnUpdate, spacer, btnDelete, btnClear);

        view.getChildren().addAll(new Label("Product Management"), table, inputRow, buttonRow);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    private void findProduct() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Find Product");
        dialog.setHeaderText("Search by ID");
        dialog.setContentText("Please enter the Product ID:");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(idStr -> {
            try {
                int id = Integer.parseInt(idStr);
                Product p = service.getById(id);
                if (p != null) {
                    fillForm(p);
                    table.getSelectionModel().select(p);
                    table.scrollTo(p);
                } else {
                    showAlert("Not Found", "Product not found.");
                }
            } catch (Exception e) {
                showAlert("Error", "Invalid ID.");
            }
        });
    }

    private void fillForm(Product p) {
        idField.setText(String.valueOf(p.getId()));
        nameField.setText(p.getName());
        categoryField.setText(p.getCategory());
        priceField.setText(String.valueOf(p.getPrice()));
    }

    private void clearForm() {
        idField.clear();
        nameField.clear();
        categoryField.clear();
        priceField.clear();
        table.getSelectionModel().clearSelection();
    }

    private void addProduct() {
        try {
            Product p = new Product(categoryField.getText(), nameField.getText(), Integer.parseInt(priceField.getText()));
            service.save(p);
            refreshTable();
            clearForm();
        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }

    private void updateProduct() {
        try {
            if (idField.getText().isEmpty()) return;
            Product p = new Product(Integer.parseInt(idField.getText()), categoryField.getText(), nameField.getText(), Integer.parseInt(priceField.getText()));
            service.update(p);
            refreshTable();
            clearForm();
        } catch (Exception e) {
            showAlert("Error", "Update failed.");
        }
    }

    private void deleteProduct() {
        Product selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        try {
            service.delete(selected.getId());
            refreshTable();
            clearForm();
        } catch (Exception e) {
            showAlert("Error", "Delete failed.");
        }
    }

    private void refreshTable() {
        productList.setAll(service.getAll());
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public VBox getView() { return view; }

    // Public method called by GUI listener
    public void refreshData() {
        refreshTable();
    }
}

//public class ProductController {
//    private final ProductService service;
//    private final VBox view;
//
//    private TableView<Product> table;
//    private ObservableList<Product> productList;
//    private TextField nameField, categoryField, priceField;
//    private TextField idField;
//
//    public ProductController(ProductService service) {
//        this.service = service;
//        this.view = new VBox(10);
//        this.view.setPadding(new Insets(10));
//        initialize();
//    }
//
//    private void initialize() {
//        table = new TableView<>();
//        productList = FXCollections.observableArrayList(service.getAll());
//        table.setItems(productList);
//        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
//
//        TableColumn<Product, Integer> colId = new TableColumn<>("ID");
//        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
//        colId.setMaxWidth(50);
//
//        TableColumn<Product, String> colName = new TableColumn<>("Name");
//        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
//
//        TableColumn<Product, String> colCategory = new TableColumn<>("Category");
//        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
//
//        TableColumn<Product, Integer> colPrice = new TableColumn<>("Price");
//        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
//
//        table.getColumns().addAll(colId, colName, colCategory, colPrice);
//
//        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
//            if (newVal != null) fillForm(newVal);
//        });
//
//        HBox inputRow = new HBox(10);
//
//        idField = new TextField();
//        idField.setPromptText("ID");
//        idField.setDisable(true);
//        idField.setPrefWidth(50);
//
//        nameField = new TextField();
//        nameField.setPromptText("Name");
//        HBox.setHgrow(nameField, Priority.ALWAYS);
//
//        categoryField = new TextField();
//        categoryField.setPromptText("Category");
//        HBox.setHgrow(categoryField, Priority.ALWAYS);
//
//        priceField = new TextField();
//        priceField.setPromptText("Price");
//        priceField.setPrefWidth(80);
//
//        inputRow.getChildren().addAll(idField, nameField, categoryField, priceField);
//
//        HBox buttonRow = new HBox(10);
//        buttonRow.setPadding(new Insets(10, 0, 0, 0));
//
//        Button btnFind = new Button("Find");
//        btnFind.setMinWidth(Region.USE_PREF_SIZE);
//        btnFind.setOnAction(e -> findProduct());
//
//        Button btnAdd = new Button("Add");
//        btnAdd.setMinWidth(Region.USE_PREF_SIZE);
//        btnAdd.setOnAction(e -> addProduct());
//
//        Button btnUpdate = new Button("Update");
//        btnUpdate.setMinWidth(Region.USE_PREF_SIZE);
//        btnUpdate.setOnAction(e -> updateProduct());
//
//        Button btnDelete = new Button("Delete");
//        btnDelete.setMinWidth(Region.USE_PREF_SIZE);
//        btnDelete.setStyle("-fx-background-color: #ffcccc; -fx-text-fill: darkred;");
//        btnDelete.setOnAction(e -> deleteProduct());
//
//        Button btnClear = new Button("Clear");
//        btnClear.setMinWidth(Region.USE_PREF_SIZE);
//        btnClear.setOnAction(e -> clearForm());
//
//        Region spacer = new Region();
//        HBox.setHgrow(spacer, Priority.ALWAYS);
//
//        buttonRow.getChildren().addAll(btnFind, btnAdd, btnUpdate, spacer, btnDelete, btnClear);
//
//        view.getChildren().addAll(new Label("Product Management"), table, inputRow, buttonRow);
//        VBox.setVgrow(table, Priority.ALWAYS);
//    }
//
//    private void findProduct() {
//        TextInputDialog dialog = new TextInputDialog();
//        dialog.setTitle("Find Product");
//        dialog.setHeaderText("Search by ID");
//        dialog.setContentText("Please enter the Product ID:");
//
//        Optional<String> result = dialog.showAndWait();
//
//        result.ifPresent(idStr -> {
//            try {
//                int id = Integer.parseInt(idStr);
//                Product p = service.getById(id);
//                if (p != null) {
//                    fillForm(p);
//                    table.getSelectionModel().select(p);
//                    table.scrollTo(p);
//                } else {
//                    showAlert("Not Found", "Product with ID " + id + " does not exist.");
//                    table.getSelectionModel().clearSelection();
//                }
//            } catch (NumberFormatException e) {
//                showAlert("Error", "ID must be a valid number.");
//            } catch (Exception e) {
//                showAlert("Error", "Find failed: " + e.getMessage());
//            }
//        });
//    }
//
//    private void fillForm(Product p) {
//        idField.setText(String.valueOf(p.getId()));
//        nameField.setText(p.getName());
//        categoryField.setText(p.getCategory());
//        priceField.setText(String.valueOf(p.getPrice()));
//    }
//
//    private void clearForm() {
//        idField.clear();
//        nameField.clear();
//        categoryField.clear();
//        priceField.clear();
//        table.getSelectionModel().clearSelection();
//    }
//
//    private void addProduct() {
//        try {
//            String name = nameField.getText();
//            String category = categoryField.getText();
//            int price = Integer.parseInt(priceField.getText());
//            Product p = new Product(category, name, price);
//            service.save(p);
//            refreshTable();
//            clearForm();
//        } catch (NumberFormatException e) {
//            showAlert("Error", "Price must be a number!");
//        } catch (Exception e) {
//            showAlert("Error", e.getMessage());
//        }
//    }
//
//    private void updateProduct() {
//        try {
//            if (idField.getText().isEmpty()) {
//                showAlert("Warning", "Select a product first.");
//                return;
//            }
//            int id = Integer.parseInt(idField.getText());
//            String name = nameField.getText();
//            String category = categoryField.getText();
//            int price = Integer.parseInt(priceField.getText());
//            Product p = new Product(id, category, name, price);
//            service.update(p);
//            refreshTable();
//            clearForm();
//        } catch (Exception e) {
//            showAlert("Error", "Update failed: " + e.getMessage());
//        }
//    }
//
//    private void deleteProduct() {
//        Product selected = table.getSelectionModel().getSelectedItem();
//        if (selected == null) {
//            showAlert("Warning", "Select a product to delete.");
//            return;
//        }
//        try {
//            service.delete(selected.getId());
//            refreshTable();
//            clearForm();
//        } catch (Exception e) {
//            showAlert("Error", "Delete failed: " + e.getMessage());
//        }
//    }
//
//    private void refreshTable() {
//        productList.setAll(service.getAll());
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
//    public void refreshData() {
//        // This calls your existing private refreshTable() method
//        refreshTable();
//    }
//
//}