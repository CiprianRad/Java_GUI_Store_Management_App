package repository.factories.text;

import domain.exceptions.EntityValidationException;
import domain.entities.Order;
import domain.entities.Product;
import repository.exceptions.RepositoryException;
import repository.factories.interfaces.IFactory;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class OrderFactory  implements IFactory<Order> {

    private static final String DATE_FORMAT = "yyyy-MM-dd";
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_FORMAT);
    private static final String DELIM = ";";
    private static final String PRODUCT_DELIM = "#";
    private static final String PRODUCT_ATTRIBUTE_DELIM = "ф";



    private String serializeProducts(Order order) {
        return order.getProducts().stream().map(
                p -> p.getId() + PRODUCT_ATTRIBUTE_DELIM +
                safe(p.getCategory()) + PRODUCT_ATTRIBUTE_DELIM +
                safe(p.getName()) + PRODUCT_ATTRIBUTE_DELIM +
                p.getPrice()).collect(Collectors.joining(PRODUCT_DELIM));
    }

    private String serializeDate (Order order) {
        return (order.getDelivary_date() != null ? dateFormat.format(order.getDelivary_date()) : "");
    }

    @Override
    public String toLine(Order order) {
        ProductFactory productFactory = new ProductFactory();
        String objects = serializeProducts(order);
        String delivaryDate = serializeDate(order);
        return order.getId() + DELIM + delivaryDate + DELIM + objects;
    }

    @Override
    public Order fromTokens(String[] tokens) throws RepositoryException, EntityValidationException {
        if (tokens.length != 3) {
            throw new RepositoryException("Invalid number of tokens for Order: expected 3");
        }

        int id = Integer.parseInt(tokens[0]);
        String productsData = tokens[2];
        String dateStr = tokens[1];

        List<Product> products = new ArrayList<>();
        ProductFactory productFactory = new ProductFactory();

        if (!productsData.isEmpty()) {
            String[] productEntries = productsData.split(PRODUCT_DELIM, -1);
            for (String productEntry : productEntries) {
                String[] productEntrySplit = productEntry.split(PRODUCT_ATTRIBUTE_DELIM, -1);
                Product product = productFactory.fromTokens(productEntrySplit);
                products.add(product);
            }
        }

        Date deliveryDate = null;
        if (!dateStr.isEmpty()) {
            try {
                deliveryDate = dateFormat.parse(dateStr);
            } catch (ParseException e) {
                throw new RepositoryException("Invalid date format for order: " + dateStr, e);
            }
        }

        return new Order(id, products, deliveryDate);
    }

    public String safe(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\n", " ").trim();
    }

}
