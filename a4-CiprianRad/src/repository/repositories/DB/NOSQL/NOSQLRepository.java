package repository.repositories.DB.NOSQL;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import domain.entities.Entity;
import domain.validators.IValidator;
import org.bson.Document;
import repository.factories.interfaces.IMongoFactory;
import repository.repositories.InMemoryRepository;

public class NOSQLRepository<E extends Entity> extends InMemoryRepository<E> {
    private final MongoCollection<Document> collection;
    private final IMongoFactory<E> factory;

    public NOSQLRepository(String connectionString, String dbName, String collectionName, IMongoFactory<E> factory, IValidator<E> validator) {
        super(validator);
        this.factory = factory;
        MongoClient client = MongoClients.create(connectionString);
        MongoDatabase database = client.getDatabase(dbName);
        this.collection = database.getCollection(collectionName);
        loadDataFromDb();
    }

    private void loadDataFromDb() {
        for (Document doc : collection.find()) {
            try {
                E entity = factory.fromDocument(doc);
                super.elements.put(entity.getId(), entity);
            } catch (Exception e) {
                System.err.println("Failed to parse a document from MongoDB: " + e.getMessage());
            }
        }
    }


    @Override
    public void add(E entity) {
        super.add(entity);
        Document doc = factory.toDocument(entity);
        collection.insertOne(doc);
    }

    @Override
    public void delete(int id) {
        super.delete(id);
        collection.deleteOne(Filters.eq("_id", id));
    }

    @Override
    public void update(E entity) {
        super.update(entity);
        Document doc = factory.toDocument(entity);
        collection.replaceOne(Filters.eq("_id", entity.getId()), doc, new ReplaceOptions().upsert(true));
    }
}