package domain.validators;


import domain.exceptions.IllegalOrderException;
import domain.entities.Order;
import domain.entities.Product;

import java.util.List;

public class OrderValidator implements IValidator<Order> {

    public void validate(Order order) {
        List<Product> products = order.getProducts();

        if (products == null || products.isEmpty()) {
            throw new IllegalOrderException("Order must contain at least one product.");
        }

    }
}