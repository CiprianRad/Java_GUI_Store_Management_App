package repository.repositories.XML;

import domain.entities.Entity;
import domain.validators.IValidator;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import repository.exceptions.RepositoryException;
import repository.factories.interfaces.IXMLFactory;
import repository.repositories.InMemoryRepository;


import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class XMLFileRepository<E extends Entity> extends InMemoryRepository<E> {

    private final Path filePath;
    private final String elementTagName;
    private final IXMLFactory<E> factory;

    public XMLFileRepository(IValidator<E> validator, Path filePath, String elementTagName, IXMLFactory<E> factory) {
        super(validator);
        this.filePath = filePath;
        this.elementTagName = elementTagName;
        this.factory = factory;
        load();
    }

    public void load () {
        if (!Files.exists(filePath)) {
            return;
        }
        try {
            if(Files.size(filePath) == 0) return;

            File fXmlFile = new File(filePath.toString());
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(fXmlFile);
            doc.getDocumentElement().normalize();

            NodeList nList = doc.getElementsByTagName(elementTagName);
            for (int i = 0; i < nList.getLength(); i++) {
                Node node = nList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    E entity = factory.fromElement(element);
                    super.add(entity);
                }
            }

        } catch (ParserConfigurationException e) {
            e.printStackTrace();
            System.err.println(e.getMessage());
            throw new RepositoryException("Error reading file " + filePath, e);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println(e.getMessage());
            throw new RepositoryException("Error reading file " + filePath, e);
        } catch (SAXException e) {
            e.printStackTrace();
            System.err.println(e.getMessage());
            throw new RepositoryException("Error reading file " + filePath, e);
        }
    };

    public void persist() {
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
//            File fXmlFile = new File(filePath.toString());
//            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
//            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
//            Document doc = dBuilder.parse(fXmlFile);
//            doc.getDocumentElement().normalize();

//
//            XMLStreamWriter writer = XMLOutputFactory.newInstance().createXMLStreamWriter(new FileWriter(filePath.toFile()));
//            writer.writeStartDocument();

            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder documentBuilder = dbFactory.newDocumentBuilder();
            Document document = documentBuilder.newDocument();
            Element rootElement = document.createElement(elementTagName + "s");
            document.appendChild(rootElement);

            for(E entity : getAll()) {
                Element element = factory.toElement(document, entity);
                rootElement.appendChild(element);
            }

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.transform(new DOMSource(document), new StreamResult(filePath.toFile()));

        }catch (IOException e) {
            e.printStackTrace();
            System.err.println(e.getMessage());
            throw new RepositoryException("Error reading file " + filePath, e);
        }
//        catch (ParserConfigurationException e) {
//            e.printStackTrace();
//            System.err.println(e.getMessage());
//        }
//        catch (SAXException e) {
//            e.printStackTrace();
//            System.err.println(e.getMessage());
//        }
        catch (ParserConfigurationException e) {
            throw new RepositoryException("Error reading file " + filePath, e) ;
        } catch (TransformerException e) {
            throw new RepositoryException("Error reading file " + filePath, e);
        }
    }

    @Override
    public void add(E element) throws RepositoryException {
        super.add(element);
        persist();
    }

    @Override
    public void update(E newElement) throws RepositoryException {
        super.update(newElement);
        persist();
    }

    @Override
    public void delete(int id) throws RepositoryException  {
        super.delete(id);
        persist();
    }

    @Override
    public void clear() {
        super.clear();
        persist();
    }

}




