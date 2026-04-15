package repositoryTest.repositories.XML;


import domain.entities.Product;
import org.junit.jupiter.api.*;
import repository.factories.XML.ProductXMLFactory;
import repository.repositories.XML.XMLFileRepository;

import java.nio.file.*;

import static org.junit.jupiter.api.Assertions.*;

//class XMLFileRepositoryTest {
//
//    class MockProductXMLFactory implements IXMLFactory<Product> {
//
//        @Override
//        public Product fromElement(Element element) {
//            int id = Integer.parseInt(element.getElementsByTagName("id").item(0).getTextContent());
//            String category = element.getElementsByTagName("category").item(0).getTextContent();
//            String name = element.getElementsByTagName("name").item(0).getTextContent();
//            int price = Integer.parseInt(element.getElementsByTagName("price").item(0).getTextContent());
//            return new Product(id, category, name, price);
//        }
//
//        @Override
//        public Element toElement(Document doc, Product product) {
//            Element productElem = doc.createElement("product");
//
//            Element idElem = doc.createElement("id");
//            idElem.setTextContent(String.valueOf(product.getId()));
//
//            Element categoryElem = doc.createElement("category");
//            categoryElem.setTextContent(product.getCategory());
//
//            Element nameElem = doc.createElement("name");
//            nameElem.setTextContent(product.getName());
//
//            Element priceElem = doc.createElement("price");
//            priceElem.setTextContent(String.valueOf(product.getPrice()));
//
//            productElem.appendChild(idElem);
//            productElem.appendChild(categoryElem);
//            productElem.appendChild(nameElem);
//            productElem.appendChild(priceElem);
//
//            return productElem;
//        }
//    }
//
//    class MockProductValidator implements IValidator<Product> {
//        @Override
//        public void validate(Product entity) throws EntityValidationException {
//            if (entity.getPrice() < 0)
//                throw new EntityValidationException("Negative price not allowed");
//        }
//    }
//
//
//    private Path tempFile;
//    private XMLFileRepository<Product> repo;
//    private MockProductXMLFactory factory;
//    private MockProductValidator validator;
//
//    private final String tagName = "product";
//
//    @BeforeEach
//    void setUp() throws IOException {
//        tempFile = Files.createTempFile("products", ".xml");
//        factory = new MockProductXMLFactory();
//        validator = new MockProductValidator();
//        repo = new XMLFileRepository<>(validator, tempFile, tagName, factory);
//    }
//
//    @AfterEach
//    void tearDown() throws IOException {
//        Files.deleteIfExists(tempFile);
//    }
//
//    @Test
//    void load_shouldReadExistingXML() throws Exception {
//        // Arrange: prepopulate valid XML
//        String xml = """
//            <products>
//                <product>
//                    <id>1</id>
//                    <category>Electronics</category>
//                    <name>Laptop</name>
//                    <price>3000</price>
//                </product>
//                <product>
//                    <id>2</id>
//                    <category>Books</category>
//                    <name>Clean Code</name>
//                    <price>100</price>
//                </product>
//            </products>
//            """;
//        Files.writeString(tempFile, xml);
//
//        // Act: reload repository
//        repo = new XMLFileRepository<>(validator, tempFile, tagName, factory);
//
//        // Assert
//        assertEquals(2, repo.getAll().size());
//        assertEquals("Laptop", repo.getById(1).getName());
//        assertEquals("Clean Code", repo.getById(2).getName());
//    }
//
//    @Test
//    void add_shouldPersistToXML() throws Exception {
//        Product p = new Product(1, "Electronics", "Mouse", 50);
//
//        repo.add(p);
//
//        String xml = Files.readString(tempFile);
//        assertTrue(xml.contains("<name>Mouse</name>"));
//        assertTrue(xml.contains("<category>Electronics</category>"));
//    }
//
//    @Test
//    void update_shouldModifyXML() throws Exception {
//        Product p = new Product(1, "Electronics", "Mouse", 50);
//        repo.add(p);
//
//        Product updated = new Product(1, "Electronics", "Mouse Pro", 70);
//        repo.update(updated);
//
//        String xml = Files.readString(tempFile);
//        assertTrue(xml.contains("<name>Mouse Pro</name>"));
//        assertTrue(xml.contains("<price>70</price>"));
//    }
//
//    @Test
//    void delete_shouldRemoveEntityFromXML() throws Exception {
//        Product p1 = new Product(1, "Electronics", "Laptop", 3000);
//        Product p2 = new Product(2, "Books", "Clean Code", 100);
//        repo.add(p1);
//        repo.add(p2);
//
//        repo.delete(1);
//
//        String xml = Files.readString(tempFile);
//        assertFalse(xml.contains("<name>Laptop</name>"));
//        assertTrue(xml.contains("<name>Clean Code</name>"));
//    }
//
//    @Test
//    void clear_shouldRemoveAllEntitiesFromXML() throws Exception {
//        repo.add(new Product(1, "Electronics", "Phone", 999));
//        repo.clear();
//        String xml = Files.readString(tempFile);
//        assertFalse(xml.contains("<product>"));
//        assertTrue(xml.contains("<products>"));
//    }
//
//    @Test
//    void constructor_shouldHandleMissingFile() {
//        Path nonExistent = tempFile.getParent().resolve("no_file.xml");
//        assertDoesNotThrow(() -> new XMLFileRepository<>(validator, nonExistent, tagName, factory));
//    }
//}

import domain.validators.ProductValidator;

import java.io.IOException;

class XMLFileRepositoryTest {

    private Path tempFile;
    private XMLFileRepository<Product> repo;
    private ProductValidator validator;
    private ProductXMLFactory factory;
    private final String tagName = "product";

    @BeforeEach
    void setUp() throws IOException {
        tempFile = Files.createTempFile("products", ".xml");
        validator = new ProductValidator();
        factory = new ProductXMLFactory();
        repo = new XMLFileRepository<>(validator, tempFile, tagName, factory);
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(tempFile);
    }

    @Test
    void load_shouldReadExistingXML() throws IOException {
        String xml = """
    <products>
        <product id="1">
            <category>Electronics</category>
            <name>Laptop</name>
            <price>3000</price>
        </product>
        <product id="2">
            <category>Books</category>
            <name>Clean Code</name>
            <price>100</price>
        </product>
    </products>
    """;
        Files.writeString(tempFile, xml);

        repo = new XMLFileRepository<>(validator, tempFile, tagName, factory);

        assertEquals(2, repo.getAll().size());
        assertEquals("Laptop", repo.getById(1).getName());
        assertEquals("Clean Code", repo.getById(2).getName());
    }


    @Test
    void add_shouldPersistToXML() throws IOException {
        Product p = new Product(1, "Electronics", "Mouse", 50);
        repo.add(p);

        String xml = Files.readString(tempFile);
        assertTrue(xml.contains("<name>Mouse</name>"));
        assertTrue(xml.contains("<price>50</price>"));
    }

    @Test
    void update_shouldModifyPersistedXML() throws IOException {
        repo.add(new Product(1, "Electronics", "Mouse", 50));

        Product updated = new Product(1, "Electronics", "Mouse Pro", 70);
        repo.update(updated);

        String xml = Files.readString(tempFile);
        assertTrue(xml.contains("<name>Mouse Pro</name>"));
        assertTrue(xml.contains("<price>70</price>"));
    }

    @Test
    void delete_shouldRemoveFromXML() throws IOException {
        repo.add(new Product(1, "Electronics", "Laptop", 3000));
        repo.add(new Product(2, "Books", "Clean Code", 100));

        repo.delete(1);

        String xml = Files.readString(tempFile);
        assertFalse(xml.contains("<name>Laptop</name>"));
        assertTrue(xml.contains("<name>Clean Code</name>"));
    }

    @Test
    void clear_shouldRemoveAllProducts() throws IOException {
        repo.add(new Product(1, "Electronics", "Phone", 999));
        repo.add(new Product(2, "Books", "Clean Architecture", 200));

        repo.clear();

        assertTrue(repo.getAll().isEmpty());
        String xml = Files.readString(tempFile);
        assertFalse(xml.contains("<product>"));
    }

    @Test
    void constructor_shouldHandleMissingFileGracefully() {
        Path nonExistent = tempFile.getParent().resolve("does_not_exist.xml");
        assertDoesNotThrow(() -> new XMLFileRepository<>(validator, nonExistent, tagName, factory));
    }
}
