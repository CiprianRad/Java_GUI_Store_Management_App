package repository.factories.interfaces;

import domain.entities.Entity;
import domain.exceptions.EntityValidationException;
import repository.exceptions.RepositoryException;

public interface IFactory<E extends Entity> {
    public String toLine(E entity);
    public E fromTokens(String[] tokens) throws RepositoryException, EntityValidationException;
}
