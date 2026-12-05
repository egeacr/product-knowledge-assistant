package kata.week02;

import java.math.BigDecimal;
import java.util.List;

/**
 * Immutable product model.
 *
 * <p>A record automatically generates: a canonical constructor, accessors
 * ({@code name()}, not {@code getName()}), {@code equals}, {@code hashCode} and {@code toString}.
 */
public record Product(
        String id,
        String name,
        String category,
        BigDecimal price,
        int stock,
        double rating,
        List<String> tags) {

    /**
     * Compact constructor: runs before the fields are assigned.
     * {@code List.copyOf} makes a defensive, unmodifiable copy so the record stays truly immutable
     * even if the caller later mutates the list it passed in.
     */
    public Product {
        tags = List.copyOf(tags);
    }
}
