package kata.week02.discount;

import java.math.BigDecimal;

/**
 * Week 2 — records, sealed interfaces and pattern matching for switch.
 *
 * <p>Rule: use a {@code switch} expression with patterns ({@code case Discount.Percentage(var p) -> ...}),
 * no {@code if/instanceof} chains and no {@code default} branch.
 * Then try this: add a new record to {@link Discount} and see what the compiler says.
 */
public final class DiscountKata {

    private DiscountKata() {
    }

    /**
     * Applies the discount to the price.
     * <ul>
     *   <li>Percentage: result is rounded to 2 decimals using {@code RoundingMode.HALF_UP}.</li>
     *   <li>Fixed: the result can never go below zero.</li>
     *   <li>None: the price is returned unchanged.</li>
     * </ul>
     */
    public static BigDecimal apply(BigDecimal price, Discount discount) {
        throw new UnsupportedOperationException("TODO: discount kata - apply");
    }

    /**
     * Human-readable label:
     * {@code Percentage(20)} → {@code "20% off"},
     * {@code Fixed(200)} → {@code "200 TL off"},
     * {@code None} → {@code "no discount"}.
     * <p>Hint: {@code BigDecimal.toPlainString()}.
     */
    public static String describe(Discount discount) {
        throw new UnsupportedOperationException("TODO: discount kata - describe");
    }
}
