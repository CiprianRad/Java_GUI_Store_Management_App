package repository.exceptions;

public class DuplicateIdException extends RepositoryException {
    public DuplicateIdException(int id) {
        super("Object with id " + id + " already exists");
    }
}