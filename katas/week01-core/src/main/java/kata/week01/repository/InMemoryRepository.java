package kata.week01.repository;

import java.util.List;
import java.util.Optional;

/**
 * Part 3 — In-memory implementation of {@link Repository}.
 *
 * <p>Design hints:
 * <ul>
 *   <li>Which Map keeps insertion order? (findAll must return entities in insertion order.)</li>
 *   <li>findAll must return a SNAPSHOT: a copy, not a live view of your map.</li>
 *   <li>Week 3 bonus question: is this class thread-safe? Would it be safe as a Spring singleton bean?</li>
 * </ul>
 *
 * <p>Tests: {@code InMemoryRepositoryTest}.
 */
public class InMemoryRepository<T extends Identifiable<ID>, ID> implements Repository<T, ID> {

    // TODO: storage field

    @Override
    public T save(T entity) {
        throw new UnsupportedOperationException("TODO: save");
    }

    @Override
    public Optional<T> findById(ID id) {
        throw new UnsupportedOperationException("TODO: findById");
    }

    @Override
    public T getById(ID id) {
        throw new UnsupportedOperationException("TODO: getById");
    }

    @Override
    public List<T> findAll() {
        throw new UnsupportedOperationException("TODO: findAll");
    }

    @Override
    public boolean existsById(ID id) {
        throw new UnsupportedOperationException("TODO: existsById");
    }

    @Override
    public void deleteById(ID id) {
        throw new UnsupportedOperationException("TODO: deleteById");
    }

    @Override
    public long count() {
        throw new UnsupportedOperationException("TODO: count");
    }
}
