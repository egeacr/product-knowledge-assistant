package kata.week01.repository;

/** Unchecked: in Spring this kind of exception is typically mapped to HTTP 404 (week 3). */
public class EntityNotFoundException extends RuntimeException {

    public EntityNotFoundException(Object id) {
        // TODO: the test expects exactly: "Entity not found: 99"
        super("TODO");
    }
}
