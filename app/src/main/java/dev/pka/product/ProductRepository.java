package dev.pka.product;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Storage abstraction for products. Given, do not change.
 *
 * <p>The service depends on this interface, not on the in-memory implementation.
 * In week 4 you will add a PostgreSQL implementation, and the service will not change at all.
 */
public interface ProductRepository {

    /** Inserts all products, replacing existing ones with the same id. */
    void saveAll(Collection<Product> products);

    /** All products in insertion order, as an unmodifiable snapshot. */
    List<Product> findAll();

    Optional<Product> findById(String id);

    int count();
}
