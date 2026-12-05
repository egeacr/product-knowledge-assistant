package kata.week02.discount;

import java.math.BigDecimal;

/**
 * A sealed interface: only the records declared below can implement it.
 * This is Java's version of a TypeScript discriminated union:
 * {@code type Discount = Percentage | Fixed | None}.
 *
 * <p>Because the compiler knows every possible subtype, a {@code switch} over a Discount
 * must handle all of them, otherwise it does not compile.
 */
public sealed interface Discount {

    /** e.g. {@code new Percentage(20)} = 20% off. */
    record Percentage(int percent) implements Discount {
        public Percentage {
            // TODO (discount kata): throw IllegalArgumentException if percent is not between 0 and 100 (inclusive).
        }
    }

    /** e.g. {@code new Fixed(new BigDecimal("200"))} = 200 TL off. */
    record Fixed(BigDecimal amount) implements Discount {
    }

    /** No discount. */
    record None() implements Discount {
    }
}
