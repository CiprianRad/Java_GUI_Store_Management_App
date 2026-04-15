package repository.repositories.JSON;

import domain.entities.Entity;
import domain.validators.IValidator;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import java.io.*;
import java.nio.file.*;


import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import repository.exceptions.RepositoryException;
import repository.factories.interfaces.IJSONFactory;
import repository.repositories.InMemoryRepository;

public class JSONFileRepository<E extends Entity> extends InMemoryRepository<E> {

    private final Path filePath;
    private final String arrayKey;
    private final IJSONFactory<E> factory;

    public JSONFileRepository(IValidator<E> validator, IJSONFactory<E> factory, Path filePath, String arrayKey) {
        super(validator);
        this.factory = factory;
        this.filePath = filePath;
        this.arrayKey = arrayKey;
        load();
    }

    public void load() {
        if (!Files.exists(filePath)) {
            return;
        }

        try (FileReader reader = new FileReader(filePath.toFile())) {
            JSONParser parser = new JSONParser();
            JSONObject root = (JSONObject) parser.parse(reader);

            JSONArray entitiesArray = (JSONArray) root.get(arrayKey);
            if (entitiesArray == null) return;

            for (Object obj : entitiesArray) {
                JSONObject jsonObject = (JSONObject) obj;
                E entity = factory.fromJSON(jsonObject);
                super.add(entity);
            }

        } catch (FileNotFoundException e) {
            e.printStackTrace();
            System.err.println(e.getMessage());
            throw new RepositoryException("File not found: " + filePath, e);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println(e.getMessage());
            throw new RepositoryException("Error reading JSON file: " + filePath, e);
        } catch (ParseException e) {
            e.printStackTrace();
            System.err.println(e.getMessage());
            throw new RepositoryException("Error parsing JSON file: " + filePath, e);
        }
    }

    public void persist() {
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }

            JSONArray entitiesArray = new JSONArray();
            for (E entity : getAll()) {
                JSONObject jsonObject = factory.toJSON(entity);
                entitiesArray.add(jsonObject);
            }

            JSONObject root = new JSONObject();
            root.put(arrayKey, entitiesArray);

            try (FileWriter writer = new FileWriter(filePath.toFile())) {
                writer.write(root.toJSONString());
                writer.flush();
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println(e.getMessage());
            throw new RepositoryException("Error writing JSON file: " + filePath, e);
        }
    }

    @Override
    public void add(E entity) throws RepositoryException {
        super.add(entity);
        persist();
    }

    @Override
    public void delete(int id) throws RepositoryException {
        super.delete(id);
        persist();
    }

    @Override
    public void update(E entity) throws RepositoryException {
        super.update(entity);
        persist();
    }
}
