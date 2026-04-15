package repositoryTest.repositories.NOSQL;


import com.mongodb.client.*;
import domain.entities.Product;
import domain.validators.IValidator;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import repository.factories.NOSQL.ProductMongoFactory;
import repository.repositories.DB.NOSQL.NOSQLRepository;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class NOSQLRepositoryTest {

    @Test
    void testNoSQLRepositoryOperations() {
        // --- 1. MOCK THE MONGO DRIVER ---
        MongoClient mockClient = mock(MongoClient.class);
        MongoDatabase mockDb = mock(MongoDatabase.class);
        MongoCollection<Document> mockCollection = mock(MongoCollection.class);
        FindIterable<Document> mockFindIterable = mock(FindIterable.class);
        MongoCursor<Document> mockCursor = mock(MongoCursor.class);

        // Setup the chain: client -> db -> collection -> find -> cursor
        when(mockClient.getDatabase(anyString())).thenReturn(mockDb);
        when(mockDb.getCollection(anyString())).thenReturn(mockCollection);
        when(mockCollection.find()).thenReturn(mockFindIterable);
        when(mockFindIterable.iterator()).thenReturn(mockCursor);

        // Mock DB having 1 existing product on load
        Document existingDoc = new Document("_id", 1).append("name", "MongoProd").append("category", "Test").append("price", 10);
        when(mockCursor.hasNext()).thenReturn(true, false); // 1 item then stop
        when(mockCursor.next()).thenReturn(existingDoc);

        // Intercept static MongoClients.create()
        try (MockedStatic<MongoClients> mockedStatic = Mockito.mockStatic(MongoClients.class)) {
            mockedStatic.when(() -> MongoClients.create(anyString())).thenReturn(mockClient);

            // --- 2. INITIALIZE REPOSITORY ---
            IValidator<Product> validator = mock(IValidator.class);
            ProductMongoFactory factory = new ProductMongoFactory();

            NOSQLRepository<Product> repo = new NOSQLRepository<>(
                    "mongodb://fake", "test_db", "products", factory, validator
            );

            // Assert Loading worked
            assertEquals(1, repo.getAll().size());
            assertEquals("MongoProd", repo.getById(1).getName());

            // --- 3. TEST ADD ---
            Product newP = new Product(2, "New", "NewProd", 20);
            repo.add(newP);

            // Verify memory update
            assertEquals(2, repo.getAll().size());
            // Verify driver call
            verify(mockCollection, times(1)).insertOne(any(Document.class));

            // --- 4. TEST DELETE ---
            repo.delete(1);

            // Verify memory update
            assertEquals(1, repo.getAll().size());
            // Verify driver call
            verify(mockCollection, times(1)).deleteOne(any(org.bson.conversions.Bson.class));

            // --- 5. TEST UPDATE ---
            newP.setName("UpdatedProd");
            repo.update(newP);

            // Verify driver call
            verify(mockCollection, times(1)).replaceOne((Bson) any(), any(), any());
        }
    }
}