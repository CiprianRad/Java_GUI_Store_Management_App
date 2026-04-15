package repository.factories.interfaces;

import domain.entities.Entity;
import domain.exceptions.EntityValidationException;
import repository.exceptions.RepositoryException;

import java.sql.ResultSet;
import java.sql.SQLException;

public interface ISQLFactory<E extends Entity> {
//    public String toSQL(E entity);
    public E fromResultSet(ResultSet resultSet) throws RepositoryException, EntityValidationException, SQLException;
}
