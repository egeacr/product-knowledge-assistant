package kata.week01.generics;

import java.util.Collection;

/**
 * Part 3 (Could) — Wildcards and PECS: "Producer Extends, Consumer Super".
 *
 * <ul>
 *   <li>{@code ? extends T}: you READ T values from it (it produces T).</li>
 *   <li>{@code ? super T}: you WRITE T values into it (it consumes T).</li>
 * </ul>
 * The signatures are given. Read them carefully before implementing. No streams, use loops.
 */
public final class GenericUtils {

    private GenericUtils() {
    }

    /**
     * Largest element according to its natural ordering. Empty collection → {@link java.util.NoSuchElementException}.
     * <p>Why {@code Comparable<? super T>} and not just {@code Comparable<T>}? Ask yourself, then ask Claude.
     */
    public static <T extends Comparable<? super T>> T maxOf(Collection<? extends T> items) {
        throw new UnsupportedOperationException("TODO: maxOf");
    }

    /** Adds every element of source to target. */
    public static <T> void copyAll(Collection<? extends T> source, Collection<? super T> target) {
        throw new UnsupportedOperationException("TODO: copyAll");
    }
}
