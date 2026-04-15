package repository.factories.XML;

import domain.entities.Product;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import repository.factories.interfaces.IXMLFactory;

public class ProductXMLFactory implements IXMLFactory<Product> {


    @Override
    public Product fromElement(Element element) {
        int id = Integer.parseInt(element.getAttribute("id"));
        String category = element.getElementsByTagName("category").item(0).getTextContent();
        String name = element.getElementsByTagName("name").item(0).getTextContent();
        int price = Integer.parseInt(element.getElementsByTagName("price").item(0).getTextContent());
        return new Product(id, category, name, price);
    }

    @Override
    public Element toElement(Document doc, Product product) {
        Element productEl = doc.createElement("product");
        productEl.setAttribute("id", String.valueOf(product.getId()));

        Element categoryEl = doc.createElement("category");
        categoryEl.setTextContent(product.getCategory());
        productEl.appendChild(categoryEl);

        Element nameEl = doc.createElement("name");
        nameEl.setTextContent(product.getName());
        productEl.appendChild(nameEl);

        Element priceEl = doc.createElement("price");
        priceEl.setTextContent(String.valueOf(product.getPrice()));
        productEl.appendChild(priceEl);

        return productEl;
    }
}
