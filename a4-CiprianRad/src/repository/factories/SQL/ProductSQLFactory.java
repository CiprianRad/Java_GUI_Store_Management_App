package repository.factories.SQL;

import domain.entities.Product;
import domain.exceptions.EntityValidationException;
import repository.exceptions.RepositoryException;
import repository.factories.interfaces.ISQLFactory;

import java.sql.ResultSet;
import java.sql.SQLException;

public class ProductSQLFactory implements ISQLFactory<Product> {

    @Override
    public Product fromResultSet(ResultSet resultSet) throws RepositoryException, EntityValidationException, SQLException {
        if (resultSet == null) {
            throw new RepositoryException("ResultSet is null");
        }
        int id = resultSet.getInt("id");
        String name = resultSet.getString("name");
        String category = resultSet.getString("category");
        int price = resultSet.getInt("price");
        return new Product(id, category, name, price);
    }
}
