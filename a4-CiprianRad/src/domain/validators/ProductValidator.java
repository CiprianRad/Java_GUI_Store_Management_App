package domain.validators;


import domain.entities.Product;
import domain.exceptions.ProductValidationException;

public class ProductValidator implements IValidator<Product> {
    @Override
    public void validate(Product product) {
        if (product.getPrice() < 0) {
            throw new ProductValidationException("Product price cannot be negative.");
        }
        if (product.getName() == null || product.getName().isBlank()) {
            throw new ProductValidationException("Product name cannot be empty.");
        }
        if (product.getCategory() == null || product.getCategory().isBlank()) {
            throw new ProductValidationException("Product category cannot be empty.");
        }
    }
}