package repository.repositories.interfaces;

import domain.entities.Entity;
import repository.exceptions.RepositoryException;

import java.util.Collection;

public interface IRepository <E extends Entity> extends Iterable<E>{

    void add (E entity) throws RepositoryException;

    void delete (int id) throws RepositoryException;

    E getById(int id) throws RepositoryException;

    void update(E entity) throws RepositoryException;

    Collection<E> getAll();

    void clear();
}
