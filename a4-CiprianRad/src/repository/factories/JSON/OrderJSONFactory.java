package repository.factories.JSON;

import domain.exceptions.EntityValidationException;
import domain.exceptions.IllegalOrderException;
import domain.entities.Order;
import domain.entities.Product;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import repository.exceptions.RepositoryException;
import repository.factories.interfaces.IJSONFactory;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class OrderJSONFactory implements IJSONFactory<Order> {

    private static final String DATE_FORMAT = "yyyy-MM-dd";
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_FORMAT);
    private final ProductJSONFactory productFactory = new ProductJSONFactory();

//    @Override
//    public Order fromJSON(JSONObject jsonObject) throws RepositoryException, EntityValidationException {
//        int id = ((Long) jsonObject.get("id")).intValue();
//
//        String dateStr = (String) jsonObject.get("delivery_date");
//        Date deliveryDate = null;
//        if (dateStr != null && !dateStr.isEmpty()) {
//            try {
//                deliveryDate = dateFormat.parse(dateStr);
//            } catch (ParseException e) {
//                throw new RepositoryException("Invalid date format in order JSON: " + dateStr, e);
//            }
//        }
//
//        JSONArray productsArray = (JSONArray) jsonObject.get("products");
//        List<Product> products = new ArrayList<>();
//        if (productsArray != null) {
//            for (Object obj : productsArray) {
//                JSONObject productObj = (JSONObject) obj;
//                products.add(productFactory.fromJSON(productObj));
//            }
//        }
//
//        return new Order(id, products, deliveryDate);
//    }

//    @Override
//    public Order fromJSON(JSONObject jsonObject) throws RepositoryException, EntityValidationException {
//        int id = ((Number) jsonObject.get("id")).intValue();
//
//        String dateStr = (String) jsonObject.get("delivery_date");
//        Date deliveryDate = null;
//        if (dateStr != null && !dateStr.isEmpty()) {
//            try {
//                deliveryDate = dateFormat.parse(dateStr);
//            } catch (ParseException e) {
//                throw new RepositoryException("Invalid date format in order JSON: " + dateStr, e);
//            }
//        }
//
//        JSONArray productsArray = (JSONArray) jsonObject.get("products");
//        List<Product> products = new ArrayList<>();
//        if (productsArray != null) {
//            for (Object obj : productsArray) {
//                JSONObject productObj = (JSONObject) obj;
//                products.add(productFactory.fromJSON(productObj));
//            }
//        }
//
//        return new Order(id, products, deliveryDate);
//    }

    @Override
    public Order fromJSON(JSONObject jsonObject) throws RepositoryException, EntityValidationException, IllegalOrderException {
        int id = ((Number) jsonObject.get("id")).intValue();

        String dateStr = (String) jsonObject.get("delivery_date");
        Date deliveryDate = null;
        if (dateStr != null && !dateStr.isEmpty()) {
            try {
                deliveryDate = dateFormat.parse(dateStr);
            } catch (ParseException e) {
                throw new RepositoryException("Invalid date format in order JSON: " + dateStr, e);
            }
        }

        JSONArray productsArray = (JSONArray) jsonObject.get("products");
        List<Product> products = new ArrayList<>();

        if (productsArray != null) {
            for (Object obj : productsArray) {
                JSONObject productObj = (JSONObject) obj;
                try {
                    Product product = productFactory.fromJSON(productObj);

                    // Validate the product before adding
                    if (product.getCategory() == null || product.getCategory().isBlank()) {
                        throw new IllegalOrderException("Invalid product in order: empty category");
                    }

                    products.add(product);
                } catch (EntityValidationException | RepositoryException e) {
                    throw new IllegalOrderException("Invalid product in order JSON");
                }
            }
        }

        return new Order(id, products, deliveryDate);
    }



    @Override
    public JSONObject toJSON(Order order) {
        JSONObject obj = new JSONObject();
        obj.put("id", order.getId());
        obj.put("delivery_date", order.getDelivary_date() != null
            ? dateFormat.format(order.getDelivary_date())
            : "");

        JSONArray productArray = new JSONArray();
        for (Product p : order.getProducts()) {
            productArray.add(productFactory.toJSON(p));
        }
        obj.put("products", productArray);
        return obj;
    }
}
