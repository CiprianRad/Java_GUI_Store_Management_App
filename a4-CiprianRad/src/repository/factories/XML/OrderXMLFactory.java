package repository.factories.XML;
import domain.exceptions.EntityValidationException;
import domain.entities.Order;
import domain.entities.Product;
import org.w3c.dom.*;
import repository.exceptions.RepositoryException;
import repository.factories.interfaces.IXMLFactory;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class OrderXMLFactory implements IXMLFactory<Order> {

    private static final String DATE_FORMAT = "yyyy-MM-dd";
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_FORMAT);
    private final ProductXMLFactory productFactory = new ProductXMLFactory();

    @Override
    public Order fromElement(Element orderElement) throws RepositoryException, EntityValidationException {
        try {

            int id = Integer.parseInt(orderElement.getAttribute("id"));

            String dateStr = getTextContent(orderElement, "delivery_date");
            Date deliveryDate = null;
            if (dateStr != null && !dateStr.isEmpty()) {
                deliveryDate = dateFormat.parse(dateStr);
            }

            List<Product> products = new ArrayList<>();
            NodeList productNodes = orderElement.getElementsByTagName("product");
            for (int i = 0; i < productNodes.getLength(); i++) {
                Node node = productNodes.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element productElement = (Element) node;
                    Product product = productFactory.fromElement(productElement);
                    products.add(product);
                }
            }

            return new Order(id, products, deliveryDate);


        } catch (ParseException e) {
            throw new RepositoryException("Invalid date format in order XML.", e);
        } catch (NumberFormatException e) {
            throw new RepositoryException("Invalid order ID format.", e);
        }
    }

    @Override
    public Element toElement(Document doc, Order order) {
        // <order id="...">
        Element orderEl = doc.createElement("order");
        orderEl.setAttribute("id", String.valueOf(order.getId()));

        // <delivery_date>...</delivery_date>
        Element dateEl = doc.createElement("delivery_date");
        if (order.getDelivary_date() != null) {
            dateEl.setTextContent(dateFormat.format(order.getDelivary_date()));
        }
        orderEl.appendChild(dateEl);

        // <products>...</products>
        Element productsEl = doc.createElement("products");
        for (Product p : order.getProducts()) {
            Element productEl = productFactory.toElement(doc, p);
            productsEl.appendChild(productEl);
        }
        orderEl.appendChild(productsEl);

        return orderEl;
    }

    /** Helper method to get text of a single tag */
    private String getTextContent(Element parent, String tagName) {
        NodeList list = parent.getElementsByTagName(tagName);
        if (list.getLength() > 0) {
            return list.item(0).getTextContent();
        }
        return null;
    }
}
