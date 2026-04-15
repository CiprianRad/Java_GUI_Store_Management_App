package repository.repositories;

import domain.entities.Entity;
import domain.validators.IValidator;
import repository.exceptions.DuplicateIdException;
import repository.exceptions.ObjectNotFoundException;
import repository.exceptions.RepositoryException;

import java.util.Collection;
import java.util.List;


public class InMemoryRepository<E extends Entity> extends AbstractRepository<E> {

    private final IValidator<E> validator;

    public InMemoryRepository(IValidator<E> validator) {
        this.validator = validator;
    }

    @Override
    public void add(E entity) throws RepositoryException {
        validator.validate(entity);
        if (elements.containsKey(entity.getId())) {
            throw new DuplicateIdException(entity.getId());
        }
        elements.put(entity.getId(), entity);
    }

    @Override
    public void delete(int id) throws RepositoryException {
        if (!elements.containsKey(id)) {
            throw new ObjectNotFoundException(id);
        }
        elements.remove(id);
    }

    @Override
    public E getById(int id) throws RepositoryException {
        E entity = elements.get(id);
        if (entity == null) {
            throw new ObjectNotFoundException(id);
        }
        return entity;
    }

    @Override
    public void update(E entity) throws RepositoryException {
        validator.validate(entity);
        if (!elements.containsKey(entity.getId())) {
            throw new ObjectNotFoundException(entity.getId());
        }
        elements.replace(entity.getId(), entity);
    }

    @Override
    public Collection<E> getAll() {
        return List.copyOf(elements.values());
    }

    @Override
    public void clear() {
        elements.clear();
    }
}


//public class InMemoryRepository<E extends Entity> extends AbstractRepository<E> {
//
////    @Override
////    public void add(E entity) {
//////        elements.put(entity.getId(), entity);
////        elements.putIfAbsent(entity.getId(), entity);
////    }
//
//    @Override
//    public void delete(int id) {
//        if (!elements.containsKey(id)) {
//            throw new EntityValidationException("Cannot delete. Entity with ID " + id + " not found.");
//        }
//        elements.remove(id);
//    }
//
//    @Override
//    public E getById(int id) {
//        return elements.get(id);
//    }
//
//    @Override
//    public void update(E entity) {
//        validator.validate(entity);
//        if (!elements.containsKey(entity.getId())) {
//            throw new EntityValidationException("Cannot update. Entity with ID " + entity.getId() + " does not exist.");
//        }
//        elements.replace(entity.getId(), entity);
//    }
//
//    @Override
//    public Collection<E> getAll() {
//        return List.copyOf(elements.values());
//    }
//
//    public InMemoryRepository(IValidator<E> validator) {
//        this.validator = validator;
//    }
//
//    public void add(E entity) {
//        validator.validate(entity);
//        if (elements.containsKey(entity.getId())) {
//            throw new EntityValidationException("Entity with ID " + entity.getId() + " already exists in repository.");
//        }
//        elements.put(entity.getId(), entity);
//    }
//}
