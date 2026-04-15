package repository.repositories.text;

import domain.entities.Entity;
import domain.validators.IValidator;
import repository.exceptions.RepositoryException;
import repository.factories.interfaces.IFactory;
import repository.repositories.InMemoryRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;

public class TextFileRepository<E extends Entity> extends InMemoryRepository<E> {

    private final Path filePath;
    private final IFactory<E> factory ;

    public TextFileRepository(IValidator<E> validator, Path filePath, IFactory<E> factory) {
        super(validator);
        this.filePath = filePath;
        this.factory = factory;
        load();
    }

    private void load() {
        if (!Files.exists(filePath)) return;
        try {
            for (String line : Files.readAllLines(filePath)) {
                if (line.isBlank()) continue;
                String[] tokens = line.split(";");
                super.add(factory.fromTokens(tokens));
            }
        } catch (IOException e) {
            throw new RepositoryException("Error reading file " + filePath, e);
        }
    }

    private void persist() {
        try {
            if (filePath.getParent() != null) {Files.createDirectories(filePath.getParent());}
            var lines = new ArrayList<String>();
            for (E element : super.getAll()) {
                lines.add(factory.toLine(element));
            }
            Files.write(filePath, lines, StandardOpenOption.CREATE , StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e ){
            throw new RepositoryException("Error persisting file " + filePath, e);
        }
    }

    @Override
    public void add(E element) throws RepositoryException {
        super.add(element);
        persist();
    }

    @Override
    public void update(E newElement) throws RepositoryException {
        super.update(newElement);
        persist();
    }

    @Override
    public void delete(int id) throws RepositoryException  {
        super.delete(id);
        persist();
    }

    @Override
    public void clear() {
        super.clear();
        persist();
    }
}
