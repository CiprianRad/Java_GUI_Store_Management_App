package repositoryTest.factories.XML;

import domain.exceptions.IllegalOrderException;
import domain.entities.Order;
import domain.entities.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import repository.factories.XML.OrderXMLFactory;
import repository.exceptions.RepositoryException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderXMLFactoryTest {

    private OrderXMLFactory factory;
    private Document doc;
    private SimpleDateFormat df;

    @BeforeEach
    void setUp() throws Exception {
        factory = new OrderXMLFactory();
        df = new SimpleDateFormat("yyyy-MM-dd");

        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = dbFactory.newDocumentBuilder();
        doc = builder.newDocument();
    }

    @Test
    void toElement_and_fromElement_roundTrip() throws Exception {
        Product p1 = new Product(1, "Electronics", "Phone", 800);
        Product p2 = new Product(2, "Kitchen", "Toaster", 200);
        Date date = df.parse("2025-11-11");

        Order order = new Order(10, List.of(p1, p2), date);

        Element el = factory.toElement(doc, order);
        Order parsed = factory.fromElement(el);

        assertEquals(order.getId(), parsed.getId());
        assertEquals(order.getProducts().size(), parsed.getProducts().size());
        assertEquals(order.getProducts().get(0).getName(), parsed.getProducts().get(0).getName());
        assertEquals(df.format(order.getDelivary_date()), df.format(parsed.getDelivary_date()));
    }

    @Test
    void fromElement_invalidDate_throws() throws RepositoryException {
        Element el = doc.createElement("order");
        el.setAttribute("id", "1");
        Element dateEl = doc.createElement("delivery_date");
        dateEl.setTextContent("bad-date");
        el.appendChild(dateEl);

        assertThrows(RepositoryException.class, () -> factory.fromElement(el));
    }

    @Test
    void fromElement_missingProducts_throws() {
        Element el = doc.createElement("order");
        el.setAttribute("id", "1");
        Element dateEl = doc.createElement("delivery_date");
        dateEl.setTextContent("2025-11-11");
        el.appendChild(dateEl);

        assertThrows(IllegalOrderException.class, () -> factory.fromElement(el));
    }

}
