package kata.week01.repository;

import java.util.*;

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

    private final Map<ID, T> storage = new LinkedHashMap<>();

    @Override
    public T save(T entity) {
        Objects.requireNonNull(entity);
        storage.put(entity.id(), entity);
        return entity;
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public T getById(ID id) {
        Optional<T> entity = findById(id);
        if (entity.isEmpty()) {
            throw new EntityNotFoundException(id);
        }
        return entity.get();
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(storage.values());
    }

    @Override
    public boolean existsById(ID id) {
        return storage.containsKey(id);
    }

    @Override
    public void deleteById(ID id) {
        storage.remove(id);
    }

    @Override
    public long count() {
        return storage.size();
    }
}
