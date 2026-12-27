package dev.pka.product;

import org.springframework.stereotype.Repository;

import java.util.*;


/**
 * TODO (T3.3): make this class thread-safe.
 * Spring creates ONE instance (singleton) and every HTTP request thread shares it.
 * A plain {@code LinkedHashMap} is not safe for concurrent writes (lost entries) or for reading while
 * another thread writes ({@code ConcurrentModificationException}).
 * Keep the contract: {@code findAll()} returns products in insertion order.
 * Think before you pick: is {@code ConcurrentHashMap} enough here? Why or why not?
 * Test: {@code InMemoryProductRepositoryConcurrencyTest}.
 */
@Repository
public class InMemoryProductRepository implements ProductRepository {

    private final Map<String, Product> products = new LinkedHashMap<>();

    @Override
    public void saveAll(Collection<Product> newProducts) {
        for(Product product: newProducts) {
            products.put(product.getId(), product);
        }

    }

    @Override
    public List<Product> findAll() {
        return List.copyOf(products.values());
    }

    @Override
    public Optional<Product> findById(String id) {
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public int count() {
        return products.size();
    }
}
