package dev.pka.product;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * TODO (T1.3): In-memory implementation of {@link ProductRepository}.
 * You already solved almost the same problem in the kata (InMemoryRepository).
 *
 * <p>Question for week 3: Spring will create ONE instance of this class and share it between all
 * HTTP requests (singleton). Is your implementation safe when two requests use it at the same time?
 */
public class InMemoryProductRepository implements ProductRepository {

    // TODO: storage field (insertion order must be kept)

    @Override
    public void saveAll(Collection<Product> products) {
        throw new UnsupportedOperationException("TODO: T1.3");
    }

    @Override
    public List<Product> findAll() {
        throw new UnsupportedOperationException("TODO: T1.3");
    }

    @Override
    public Optional<Product> findById(String id) {
        throw new UnsupportedOperationException("TODO: T1.3");
    }

    @Override
    public int count() {
        throw new UnsupportedOperationException("TODO: T1.3");
    }
}
