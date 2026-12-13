package kata.week01.generics;

import java.util.Collection;
import java.util.NoSuchElementException;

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

    public static <T extends Comparable<? super T>> T maxOf(Collection<? extends T> items) {
        if (items.isEmpty()) {
            throw new NoSuchElementException("Collection is empty");
        }
        T max = null;
        for (T item : items) {
            if (max == null || item.compareTo(max) > 0) {
                max = item;
            }
        }
        return max;
    }

    public static <T> void copyAll(Collection<? extends T> source, Collection<? super T> target) {
        for (T item : source) {
            target.add(item);

        }
    }
}
