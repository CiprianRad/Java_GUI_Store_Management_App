package repository.repositories.binary;

import domain.entities.Entity;
import domain.validators.IValidator;
import repository.exceptions.RepositoryException;
import repository.repositories.InMemoryRepository;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class BinaryFileRepository<E extends Entity> extends InMemoryRepository<E> {
    private final Path filePath;

    public BinaryFileRepository(IValidator<E> validator, Path filePath) {
        super(validator);
        this.filePath = filePath;
        load();
    }

//    public void load() {
//        if (!Files.exists(filePath)) return;
//        try {
//            if (Files.size(filePath) == 0) return;
//
//            try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(filePath))) {
//                List<E> objectlist = (List<E>) ois.readObject();
//                super.clear();
//                for (E element : objectlist) {
//                    super.add(element);
//                }
//            }
//
//        } catch (IOException | ClassNotFoundException ex) {
//            throw new RepositoryException("Error reading file " + filePath, ex);
//        }
//    }


//    public void persist() {
//        try {
//            if (filePath.getParent() != null)
//                Files.createDirectories(filePath.getParent());
//
//            try (ObjectOutputStream oos = new ObjectOutputStream(
//                    Files.newOutputStream(filePath, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING))) {
//                oos.writeObject(getAll()); // <-- write the entire list at once
//            }
//
//        } catch (IOException e) {
//            throw new RepositoryException("Error writing file " + filePath, e);
//        }
//    }



//    public void load() {
//        if (!Files.exists(filePath)) return;
//        try {
//            if (Files.size(filePath) == 0) return; // skip empty files
//
//            try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(filePath))) {
//                Object obj = ois.readObject();
//                if (!(obj instanceof List<?> objectlist)) return; // invalid data, skip loading
//
//                super.clear();
//                for (Object element : objectlist) {
//                    super.add((E) element);
//                }
//            }
//
//        } catch (IOException | ClassNotFoundException ex) {
//            throw new RepositoryException("Error reading file " + filePath, ex);
//        }
//    }


    public void load() {
        if (!Files.exists(filePath)) {return;}
        try{
            if(Files.size(filePath) == 0) return;
            ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(filePath));
            List<E> objectlist = (List<E>) ois.readObject();
            super.clear();
            for (var obj : objectlist) {
                super.add(obj);
            }

            } catch (ClassNotFoundException ex) {
            throw new RepositoryException("Error reading file " + filePath, ex);
        } catch (IOException ex) {
            throw new RepositoryException(ex.getMessage(), ex);
        }
    }

//    public void persist() {
//        try{
//            if(filePath.getParent() != null) {
//                Files.createDirectories(filePath.getParent());}
//        } catch (IOException e) {
//            System.out.println("Error creating directories for missing file!");
//        }
//        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(filePath,  StandardOpenOption.CREATE,
//            StandardOpenOption.TRUNCATE_EXISTING))) {
//            for (E element : getAll()) {
//                oos.writeObject(element);
//        }
//        } catch (IOException e) {
//            e.printStackTrace();
//            throw new RepositoryException("Error writing file " + filePath, e);
//        }
//    }

    public void persist() {
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }

            try (ObjectOutputStream oos = new ObjectOutputStream(
                    Files.newOutputStream(filePath, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING))) {
                oos.writeObject(getAll()); // write the entire list at once
            }

        } catch (IOException e) {
            throw new RepositoryException("Error writing file " + filePath, e);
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
