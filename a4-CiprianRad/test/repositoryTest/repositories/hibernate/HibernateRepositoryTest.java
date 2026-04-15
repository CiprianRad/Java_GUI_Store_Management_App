package repositoryTest.repositories.hibernate;

import domain.entities.Entity;
import domain.validators.IValidator;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.exceptions.RepositoryException;
import repository.repositories.DB.hibernate.HibernateRepository;


import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class HibernateRepositoryTest {

//    private SessionFactory mockSessionFactory;
//    private Session mockSession;
//    private Transaction mockTransaction;
//    private IValidator<TestEntity> mockValidator;
//
//    private HibernateRepository<TestEntity> repository;
//
//    // A dummy entity for testing purposes
//    static class TestEntity implements Entity {
//        private int id;
//        public TestEntity(int id) { this.id = id; }
//        @Override public int getId() { return id; }
//        @Override public String toString() { return "TestEntity:" + id; }
//    }
//
//    @BeforeEach
//    void setUp() throws Exception {
//        mockSessionFactory = mock(SessionFactory.class);
//        mockSession = mock(Session.class);
//        mockTransaction = mock(Transaction.class);
//        mockValidator = mock(IValidator.class);
//
//        when(mockSessionFactory.openSession()).thenReturn(mockSession);
//        when(mockSession.beginTransaction()).thenReturn(mockTransaction);

//        // This bypasses the static block or overwrites whatever it loaded
//        injectMockSessionFactory(mockSessionFactory);
//
//        repository = new HibernateRepository<>(TestEntity.class, mockValidator);
//    }
//
//    // --- Reflection Helper to set private static field ---
//    private void injectMockSessionFactory(SessionFactory factory) throws Exception {
//        Field field = HibernateRepository.class.getDeclaredField("sessionFactory");
//        field.setAccessible(true);
//        // "null" because it's a static field
//        field.set(null, factory);
//    }

//
//    @Test
//    void testAdd_Success() {
//        TestEntity entity = new TestEntity(1);
//
//        repository.add(entity);
//        verify(mockValidator).validate(entity);
//        verify(mockSession).beginTransaction();
//        verify(mockSession).save(entity);
//        verify(mockTransaction).commit();
//        verify(mockSession).close();
//    }
//
//    @Test
//    void testAdd_RollbackOnFailure() {
//        TestEntity entity = new TestEntity(1);

//        doThrow(new RuntimeException("DB Error")).when(mockSession).save(entity);
//
//        assertThrows(RepositoryException.class, () -> repository.add(entity));
//        verify(mockTransaction).rollback();
//        verify(mockSession).close();
//    }
//
//    @Test
//    void testUpdate_Success() {
//        TestEntity entity = new TestEntity(1);
//
//        repository.update(entity);
//
//        verify(mockValidator).validate(entity);
//        verify(mockSession).merge(entity);
//        verify(mockTransaction).commit();
//    }
//
//    @Test
//    void testDelete_Success() {
//        int id = 10;
//        TestEntity existing = new TestEntity(id);

//        when(mockSession.get(TestEntity.class, id)).thenReturn(existing);
//
//        repository.delete(id);
//
//        verify(mockSession).remove(existing);
//        verify(mockTransaction).commit();
//    }
//
//    @Test
//    void testDelete_NotFound_ThrowsException() {
//        int id = 99;
//        // Simulate entity not found (returns null)
//        when(mockSession.get(TestEntity.class, id)).thenReturn(null);
//
//        assertThrows(RepositoryException.class, () -> repository.delete(id));
//
//        // Ensure we didn't try to remove null
//        verify(mockSession, never()).remove(any());
//        // In your code, you don't explicitly rollback on logic errors, but session closes
//        verify(mockSession).close();
//    }
//
//    @Test
//    void testGetById_Success() {
//        TestEntity expected = new TestEntity(5);
//        when(mockSession.get(TestEntity.class, 5)).thenReturn(expected);
//
//        TestEntity result = repository.getById(5);
//
//        assertEquals(expected, result);
//    }
//
//    @Test
//    void testGetAll_Success() {
//        Query mockQuery = mock(Query.class);
//        List<TestEntity> expectedList = Collections.singletonList(new TestEntity(1));
//        when(mockSession.createQuery(anyString(), eq(TestEntity.class))).thenReturn(mockQuery);
//        when(mockQuery.list()).thenReturn(expectedList);
//
//        List<TestEntity> results = repository.getAll();
//
//        assertEquals(1, results.size());
//        assertEquals(1, results.get(0).getId());
//    }
//
//    @Test
//    void testGetAll_ThrowsException() {
//        when(mockSession.createQuery(anyString(), eq(TestEntity.class))).thenThrow(new RuntimeException("Query failed"));
//
//        assertThrows(RepositoryException.class, () -> repository.getAll());
//    }
}