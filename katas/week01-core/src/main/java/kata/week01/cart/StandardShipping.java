package kata.week01.cart;

import kata.week01.money.Money;

import java.math.BigDecimal;

/**
 * Standard shipping: 50.00 per order, FREE when the subtotal is 500.00 or more.
 * Use the currency of the subtotal.
 *
 * <p>Tip: keep 50.00 and 500.00 as {@code private static final} constants instead of magic numbers.
 */
public class StandardShipping implements ShippingPolicy {

    private static final BigDecimal FEE = new BigDecimal("50.00");
    private static final BigDecimal FEE_THRESHOLD = new BigDecimal("500.00");

    @Override
    public Money shippingCost(Money subtotal) {

        if(subtotal.amount().compareTo(FEE_THRESHOLD) >= 0) {
            return Money.zero(subtotal.currency());
        }
        return new Money(FEE, subtotal.currency());
    }
}
