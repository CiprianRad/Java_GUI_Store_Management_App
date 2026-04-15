package repository.exceptions;

public class ObjectNotFoundException extends RepositoryException {
    public ObjectNotFoundException(int id) {
        super("Object with id " + id + " not found");
    }
}