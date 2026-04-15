package repository.factories.JSON;
import domain.exceptions.EntityValidationException;
import domain.entities.Product;
import org.json.simple.JSONObject;
import repository.exceptions.RepositoryException;
import repository.factories.interfaces.IJSONFactory;

public class ProductJSONFactory implements IJSONFactory<Product> {


@Override
public Product fromJSON(JSONObject jsonObject) throws RepositoryException, EntityValidationException {
    Object idObj = jsonObject.get("id");
    Object priceObj = jsonObject.get("price");

    int id = (idObj instanceof Long) ? ((Long) idObj).intValue() : ((Integer) idObj);
    int price = (priceObj instanceof Long) ? ((Long) priceObj).intValue() : ((Integer) priceObj);

    String category = (String) jsonObject.get("category");
    String name = (String) jsonObject.get("name");

    return new Product(id, category, name, price);
}

    @Override
    public JSONObject toJSON(Product product) {
        JSONObject obj = new JSONObject();
        obj.put("id", product.getId());
        obj.put("category", product.getCategory());
        obj.put("name", product.getName());
        obj.put("price", product.getPrice());
        return obj;
    }
}
