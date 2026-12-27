package dev.pka.product;

import org.springframework.stereotype.Repository;

import java.util.*;


/**
 /**
 * Thread-safe in-memory repository. All methods are synchronized because
 every HTTP request thread shares this single instance.
 * ConcurrentHashMap was not used because it does not keep insertion order.
 * Trade-off: only one thread can access the catalog at a time.
 */

@Repository
public class InMemoryProductRepository implements ProductRepository {

    private final Map<String, Product> products = new LinkedHashMap<>();



    @Override
    public synchronized void saveAll(Collection<Product> newProducts) {
        for(Product product: newProducts) {
            products.put(product.getId(), product);
        }

    }

    @Override
    public synchronized List<Product> findAll() {
        return List.copyOf(products.values());
    }

    @Override
    public synchronized Optional<Product> findById(String id) {
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public synchronized int count() {
        return products.size();
    }
}
