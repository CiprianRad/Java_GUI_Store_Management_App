package repository.repositories.DB.hibernate;

import domain.entities.Entity;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import repository.exceptions.RepositoryException;
import repository.repositories.interfaces.IRepository;

import java.io.File;
import java.util.List;
import domain.validators.IValidator;

public class HibernateRepository<T extends Entity> implements IRepository<T> {
    private final Class<T> type;
    private final IValidator<T> validator;
    private static SessionFactory sessionFactory;

//    static {
//        try {
//            sessionFactory = new Configuration().configure().buildSessionFactory();
//        } catch (Throwable ex) {
//            System.err.println("Hibernate init failed: " + ex);
//            throw new ExceptionInInitializerError(ex);
//        }
//    }

    static {
        try {
            File cfgFile = new File("a4-CiprianRad/hibernate.cfg.xml");
            if (!cfgFile.exists()) {
                cfgFile = new File("hibernate.cfg.xml");
            }
//            System.out.println("Loading Hibernate config from: " + cfgFile.getAbsolutePath());

            if (!cfgFile.exists()) {
                throw new RuntimeException("CRITICAL: hibernate.cfg.xml not found at " + cfgFile.getAbsolutePath());
            }
            sessionFactory = new Configuration()
                    .configure(cfgFile)
                    .buildSessionFactory();

        } catch (Throwable ex) {
            System.err.println("Hibernate init failed: " + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public HibernateRepository(Class<T> type, IValidator<T> validator) {
        this.type = type;
        this.validator = validator;
    }

    @Override
    public void add(T entity) {
        if (validator != null) {
            validator.validate(entity);
        }

        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
//            session.persist(entity);
//                session.merge(entity);
                session.save(entity);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RepositoryException("Hibernate add failed", e);
        }
    }

    @Override
    public void update(T entity) {
        if (validator != null) {
            validator.validate(entity);
        }

        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.merge(entity);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RepositoryException("Hibernate update failed", e);
        }
    }
    @Override
    public void delete(int id) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            T entity = session.get(type, id);
            if (entity != null) {
                session.remove(entity);
                transaction.commit();
            } else {
                throw new RepositoryException("Entity not found: " + id);
            }
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RepositoryException("Hibernate delete failed", e);
        }
    }

    @Override
    public T getById(int id) {
        try (Session session = sessionFactory.openSession()) {
            return session.get(type, id);
        } catch (Exception e) {
            throw new RepositoryException("Hibernate getById failed", e);
        }
    }

    @Override
    public List<T> getAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("from " + type.getName(), type).list();
        } catch (Exception e) {
            throw new RepositoryException("Hibernate getAll failed", e);
        }
    }

    @Override
    public void clear() {}

    @Override
    public java.util.Iterator<T> iterator() { return getAll().iterator(); }
}