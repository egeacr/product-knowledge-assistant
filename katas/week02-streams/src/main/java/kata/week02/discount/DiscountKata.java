package kata.week02.discount;

import java.math.BigDecimal;
import java.math.RoundingMode;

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
        return switch (discount) {
            case Discount.Percentage(var percent) -> price.multiply(BigDecimal.valueOf(100-percent)).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            case Discount.Fixed (var amount) -> price.subtract(amount).max(BigDecimal.ZERO);
            case Discount.None() -> price;
        };
    }

    /**
     * Human-readable label:
     * {@code Percentage(20)} → {@code "20% off"},
     * {@code Fixed(200)} → {@code "200 TL off"},
     * {@code None} → {@code "no discount"}.
     * <p>Hint: {@code BigDecimal.toPlainString()}.
     */
    public static String describe(Discount discount) {
        return switch (discount) {
            case Discount.Percentage(var percent) -> percent + "% off";
            case Discount.Fixed (var amount) -> (amount.toPlainString() + " TL off") ;
            case Discount.None() -> "no discount";
        };    }
}
