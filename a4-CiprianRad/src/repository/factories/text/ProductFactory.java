package repository.factories.text;

import domain.exceptions.EntityValidationException;
import domain.entities.Product;
import domain.exceptions.ProductValidationException;
import repository.exceptions.RepositoryException;
import repository.factories.interfaces.IFactory;

public class ProductFactory implements IFactory<Product> {

    private static final String DELIM = ";";

    @Override
    public String toLine(Product product) {
        return product.getId() + DELIM + (product.getCategory()) + DELIM + safe(product.getName()) + DELIM + product.getPrice();
    }

    @Override
    public Product fromTokens(String[] tokens) throws RepositoryException, EntityValidationException {
        if (tokens.length != 4) {
            throw new RepositoryException("Invalid number of tokens");
        }
        if (tokens[0].isEmpty()) {
            throw new ProductValidationException("Product id is empty");
        }
        if (tokens[1].isEmpty()) {
            throw new ProductValidationException("Product category is empty");
        }
        if (tokens[2].isEmpty()) {
            throw new ProductValidationException("Product name is empty");
        }
        if (tokens[3].isEmpty()) {
            throw new ProductValidationException("Product price is empty");
        }

        int id = Integer.parseInt(tokens[0]);
        String category = tokens[1];
        String name = tokens[2];
        int price = Integer.parseInt(tokens[3]);
        return new Product(id, category, name, price);
    }

    String safe(String s) {
        if (s == null) {
            return  "";
        } else {
            return s.replace( "\n" , " ").trim();
        }
    }
}
