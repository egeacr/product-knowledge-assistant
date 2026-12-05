package dev.pka.product;

import java.util.List;
import java.util.Optional;

/**
 * TODO (T1.3): Business logic for the catalog.
 *
 * <p>The repository comes in through the constructor (constructor injection). Keep it in a
 * {@code private final} field. This week: use loops, no streams. In week 2 you will refactor to streams
 * and the tests will tell you if you broke anything.
 *
 * <p>Tests: {@code ProductServiceTest}.
 */
public class ProductService {

    public ProductService(ProductRepository repository) {
        throw new UnsupportedOperationException("TODO: T1.3");
    }

    /** All products, in insertion order. */
    public List<Product> findAll() {
        throw new UnsupportedOperationException("TODO: T1.3");
    }

    /** The product, or {@link ProductNotFoundException}. */
    public Product getById(String id) {
        throw new UnsupportedOperationException("TODO: T1.3");
    }

    /** Products whose name contains the query, case-insensitive. Null or blank query → all products. */
    public List<Product> searchByName(String query) {
        throw new UnsupportedOperationException("TODO: T1.3");
    }

    public List<Product> findByCategory(Category category) {
        throw new UnsupportedOperationException("TODO: T1.3");
    }

    /** The cheapest product of the category that is in stock, or empty. */
    public Optional<Product> cheapestInStock(Category category) {
        throw new UnsupportedOperationException("TODO: T1.3");
    }
}
