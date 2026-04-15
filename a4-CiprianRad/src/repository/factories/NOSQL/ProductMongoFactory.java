package repository.factories.NOSQL;

import domain.entities.Product;
import repository.factories.interfaces.IMongoFactory;
import org.bson.Document;

public class ProductMongoFactory implements IMongoFactory<Product> {
    @Override
    public Product fromDocument(Document doc) {
        int id = doc.getInteger("_id");
        String name = doc.getString("name");
        String category = doc.getString("category");
        int price = doc.getInteger("price");
        return new Product(id, category, name, price);
    }

    @Override
    public Document toDocument(Product p) {
        return new Document()
                .append("_id", p.getId())
                .append("name", p.getName())
                .append("category", p.getCategory())
                .append("price", p.getPrice());
    }
}