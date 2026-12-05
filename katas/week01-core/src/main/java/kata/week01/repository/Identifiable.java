package kata.week01.repository;

/** Anything that has an id of type {@code ID}. */
public interface Identifiable<ID> {

    ID id();
}
