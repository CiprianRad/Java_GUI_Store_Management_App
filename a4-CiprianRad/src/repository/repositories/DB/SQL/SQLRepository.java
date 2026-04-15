package repository.repositories.DB.SQL;

import domain.entities.Entity;
import domain.entities.Order;
import domain.entities.Product;
import domain.validators.IValidator;
import repository.exceptions.RepositoryException;
import repository.factories.interfaces.ISQLFactory;
import repository.factories.SQL.ProductSQLFactory;
import repository.repositories.InMemoryRepository;

import java.io.File;
import java.sql.*;
import java.util.*;

public class SQLRepository<E extends  Entity> extends InMemoryRepository<E> {

    private final String url;
    private final String tableName;
    private final ISQLFactory<E> factory;

    public SQLRepository(String dbPath, String tableName, ISQLFactory<E> factory, IValidator<E> validator) {
        super(validator);
        this.url = "jdbc:sqlite:" + dbPath;
        this.tableName = tableName;
        this.factory = factory;

        File dbFile = new File(dbPath);
        File parentDir = dbFile.getParentFile();
        if (!parentDir.exists()) {
            parentDir.mkdirs();
        }

        createTablesIfNotExists();
        loadDataFromDb();
    }


    private void loadDataFromDb() {
        String sql = "SELECT * FROM " + tableName;
        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                E entity = factory.fromResultSet(rs);

                if (entity instanceof Order order) {
                    order.setProducts(fetchProductsForOrder(order.getId(), conn));
                }
                super.elements.put(entity.getId(), entity);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Failed to load data from SQLite into Memory", e);
        }
    }

    private void createTablesIfNotExists() {
        try (Connection conn = DriverManager.getConnection(url); Statement stmt = conn.createStatement()) {
            if (tableName.equalsIgnoreCase("products")) {
                stmt.execute("CREATE TABLE IF NOT EXISTS products (id INTEGER PRIMARY KEY, name TEXT, category TEXT, price INTEGER)");
            } else if (tableName.equalsIgnoreCase("orders")) {
                stmt.execute("CREATE TABLE IF NOT EXISTS orders (id INTEGER PRIMARY KEY, delivery_date INTEGER)");
                stmt.execute("""
                    CREATE TABLE IF NOT EXISTS order_items (
                        order_id INTEGER, product_id INTEGER,
                        FOREIGN KEY(order_id) REFERENCES orders(id) ON DELETE CASCADE,
                        FOREIGN KEY(product_id) REFERENCES products(id),
                        PRIMARY KEY (order_id, product_id)
                    )""");
            }
        } catch (SQLException e) {
            throw new RepositoryException("Error creating tables", e);
        }
    }

    @Override
    public void add(E entity) throws RepositoryException {
        super.add(entity);

        if (entity instanceof Product p) {
            saveProduct(p);
        } else if (entity instanceof Order o) {
            saveOrder(o);
        }
    }

    @Override
    public void delete(int id) throws RepositoryException {
        super.delete(id);

        String sql = "DELETE FROM " + tableName + " WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Error deleting from DB", e);
        }
    }

    @Override
    public void update(E entity) throws RepositoryException {
        super.update(entity);

        if (entity instanceof Product p) {
            updateProduct(p);
        } else if (entity instanceof Order o) {
            updateOrder(o);
        }
    }

    private void saveProduct(Product p) {
        String sql = "INSERT INTO products(id, name, category, price) VALUES(?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            ps.setString(2, p.getName());
            ps.setString(3, p.getCategory());
            ps.setInt(4, p.getPrice());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Error saving Product", e);
        }
    }

    private void saveOrder(Order o) {
        String insertOrder = "INSERT INTO orders(id, delivery_date) VALUES(?, ?)";
        String insertLinks = "INSERT INTO order_items(order_id, product_id) VALUES(?, ?)";

        Connection conn = null;
        try {
            conn = DriverManager.getConnection(url);
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(insertOrder)) {
                ps.setInt(1, o.getId());
                ps.setLong(2, o.getDelivary_date().getTime());
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(insertLinks)) {
                for (Product p : o.getProducts()) {
                    ps.setInt(1, o.getId());
                    ps.setInt(2, p.getId());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) {}
            throw new RepositoryException("Error saving Order", e);
        } finally {
            if (conn != null) try { conn.close(); } catch (SQLException ex) {}
        }
    }

    private void updateProduct(Product p) {
        String sql = "UPDATE products SET name=?, category=?, price=? WHERE id=?";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getCategory());
            ps.setInt(3, p.getPrice());
            ps.setInt(4, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Error updating Product", e);
        }
    }

    private void updateOrder(Order o) {
        String updateOrder = "UPDATE orders SET delivery_date=? WHERE id=?";
        String deleteLinks = "DELETE FROM order_items WHERE order_id=?";
        String insertLinks = "INSERT INTO order_items(order_id, product_id) VALUES(?, ?)";

        Connection conn = null;
        try {
            conn = DriverManager.getConnection(url);
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(updateOrder)) {
                ps.setLong(1, o.getDelivary_date().getTime());
                ps.setInt(2, o.getId());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(deleteLinks)) {
                ps.setInt(1, o.getId());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(insertLinks)) {
                for (Product p : o.getProducts()) {
                    ps.setInt(1, o.getId());
                    ps.setInt(2, p.getId());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) {}
            throw new RepositoryException("Error updating Order", e);
        } finally {
            if (conn != null) try { conn.close(); } catch (SQLException ex) {}
        }
    }

    private List<Product> fetchProductsForOrder(int orderId, Connection conn) throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = """
            SELECT p.* FROM products p
            JOIN order_items oi ON p.id = oi.product_id
            WHERE oi.order_id = ?
        """;
        ProductSQLFactory pFactory = new ProductSQLFactory();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                try {
                    products.add(pFactory.fromResultSet(rs));
                } catch (Exception e) {
                    throw new SQLException("Mapping Error", e);
                }
            }
        }
        return products;
    }
}