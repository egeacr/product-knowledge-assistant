package dev.pka.product;

import org.springframework.stereotype.Repository;

import java.util.*;

/**
 * TODO (T1.3): In-memory implementation of {@link ProductRepository}.
 * You already solved almost the same problem in the kata (InMemoryRepository).
 *
 * <p>Question for week 3: Spring will create ONE instance of this class and share it between all
 * HTTP requests (singleton). Is your implementation safe when two requests use it at the same time?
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
