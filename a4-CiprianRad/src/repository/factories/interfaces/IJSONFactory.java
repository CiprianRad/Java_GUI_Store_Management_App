package repository.factories.interfaces;

import domain.entities.Entity;
import domain.exceptions.EntityValidationException;
import org.json.simple.JSONObject;
import repository.exceptions.RepositoryException;

public interface IJSONFactory<E extends Entity> {
    E fromJSON(JSONObject jsonObject) throws RepositoryException, EntityValidationException;
    JSONObject toJSON(E entity);
}

