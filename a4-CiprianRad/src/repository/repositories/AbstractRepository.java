package repository.repositories;

import domain.entities.Entity;
import domain.validators.IValidator;
import repository.repositories.interfaces.IRepository;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public abstract class AbstractRepository<E extends Entity> implements IRepository<E> {
    protected Map<Integer,E> elements = new HashMap<>();
    protected IValidator<E> validator;

    @Override
    public Iterator<E> iterator() {
        return elements.values().iterator();
    }
}
