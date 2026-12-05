package kata.week01.repository;

import java.util.List;
import java.util.Optional;

/**
 * Part 3 — A generic repository.
 *
 * <p>Read the type parameters out loud:
 * "T can be any type, as long as it is {@code Identifiable} with an id of type ID."
 * That bound is what lets the implementation call {@code entity.id()}.
 *
 * <p>Spring Data's {@code JpaRepository<Product, Long>} is the same idea. You will use it in week 4.
 */
public interface Repository<T extends Identifiable<ID>, ID> {

    /** Inserts, or replaces the entity with the same id. Returns the saved entity. null → NullPointerException. */
    T save(T entity);

    /** The entity, or an empty Optional. Use when "not found" is a normal outcome. */
    Optional<T> findById(ID id);

    /** The entity, or {@link EntityNotFoundException}. Use when "not found" is an error. */
    T getById(ID id);

    /** All entities in insertion order, as an unmodifiable SNAPSHOT (later saves do not change it). */
    List<T> findAll();

    boolean existsById(ID id);

    /** Removes the entity. Does nothing if it does not exist. */
    void deleteById(ID id);

    long count();
}
