package dev.pka.product;

import org.springframework.stereotype.Repository;

import java.util.*;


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
