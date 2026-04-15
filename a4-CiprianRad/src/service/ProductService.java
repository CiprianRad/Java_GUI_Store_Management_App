package service;

import domain.entities.Product;
import repository.repositories.interfaces.IRepository;

import java.util.List;

public class ProductService {

    public IRepository<Product> products;

    public void save(Product product){
            products.add(product);
    }

    public void delete(int id) {
        products.delete(id);
    }

    public void update(Product product) {
        products.update(product);
    }

    public List<Product> getAll() {
        return (List<Product>) products.getAll();
    }

    public Product getById(int id) {
        return products.getById(id);
    }

    public ProductService(IRepository<Product> products) {
        this.products = products;
    }

    public IRepository<Product> getRepository() {
        return products;
    }
}
