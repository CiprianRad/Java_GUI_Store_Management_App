package repository.factories.SQL;

import domain.entities.Order;
import domain.entities.Product;
import domain.exceptions.EntityValidationException;
import repository.exceptions.RepositoryException;
import repository.factories.interfaces.ISQLFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class OrderSQLFactory implements ISQLFactory<Order> {

    @Override
    public Order fromResultSet(ResultSet resultSet) throws RepositoryException, EntityValidationException, SQLException {
        if (resultSet == null) {
            throw new RepositoryException("ResultSet can't be null");
        }
        int id = resultSet.getInt("id");
        List<Product> tempProducts = new ArrayList<>();
        tempProducts.add(new Product(0, "TEMP", "TEMP", 0));
        long dateMillis = resultSet.getLong("delivery_date");
        Date date = new Date(dateMillis);
        Order order = new Order(id, tempProducts, date);
        order.getProducts().clear();
        return order;
    }
}
