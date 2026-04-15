package repository.factories.interfaces;

import domain.entities.Entity;
import org.bson.Document;

public interface IMongoFactory<E extends Entity> {
    E fromDocument(Document doc);
    Document toDocument(E entity);
}