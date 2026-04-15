package repository.factories.interfaces;

import domain.entities.Entity;
import domain.exceptions.EntityValidationException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import repository.exceptions.RepositoryException;

public interface IXMLFactory <E extends Entity> {
    E fromElement(Element element) throws RepositoryException, EntityValidationException;
    Element toElement(Document doc, E entity);
}
