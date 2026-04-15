package repository.factories.NOSQL;


import domain.entities.Order;
import domain.entities.Product;
import repository.factories.interfaces.IMongoFactory;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class OrderMongoFactory implements IMongoFactory<Order> {
    @Override
    public Order fromDocument(Document doc) {
        int id = doc.getInteger("_id");
        Date date = doc.getDate("delivery_date");

        List<Document> productDocs = doc.getList("products", Document.class);
        List<Product> products = new ArrayList<>();

        if (productDocs != null) {
            for (Document pDoc : productDocs) {
                products.add(new Product(
                        pDoc.getInteger("_id"),
                        pDoc.getString("category"),
                        pDoc.getString("name"),
                        pDoc.getInteger("price")
                ));
            }
        }
        return new Order(id, products, date);
    }

    @Override
    public Document toDocument(Order order) {
        List<Document> productDocs = new ArrayList<>();
        for (Product p : order.getProducts()) {
            productDocs.add(new Document()
                    .append("_id", p.getId())
                    .append("name", p.getName())
                    .append("category", p.getCategory())
                    .append("price", p.getPrice())
            );
        }

        return new Document()
                .append("_id", order.getId())
                .append("delivery_date", order.getDelivary_date())
                .append("products", productDocs);
    }
}