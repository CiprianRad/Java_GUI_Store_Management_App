package repositoryTest.factories.XML;

import domain.entities.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import repository.factories.XML.ProductXMLFactory;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import static org.junit.jupiter.api.Assertions.*;

class ProductXMLFactoryTest {

    private ProductXMLFactory factory;
    private Document doc;

    @BeforeEach
    void setUp() throws Exception {
        factory = new ProductXMLFactory();

        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = dbFactory.newDocumentBuilder();
        doc = builder.newDocument();
    }

    @Test
    void toElement_and_fromElement_roundTrip() {
        Product p = new Product(1, "Electronics", "Laptop", 3000);

        Element el = factory.toElement(doc, p);
        Product parsed = factory.fromElement(el);

        assertEquals(p.getId(), parsed.getId());
        assertEquals(p.getCategory(), parsed.getCategory());
        assertEquals(p.getName(), parsed.getName());
        assertEquals(p.getPrice(), parsed.getPrice());
    }
}
