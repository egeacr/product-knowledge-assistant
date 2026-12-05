package kata.week01.cart;

import kata.week01.money.Money;

/**
 * Standard shipping: 50.00 per order, FREE when the subtotal is 500.00 or more.
 * Use the currency of the subtotal.
 *
 * <p>Tip: keep 50.00 and 500.00 as {@code private static final} constants instead of magic numbers.
 */
public class StandardShipping implements ShippingPolicy {

    @Override
    public Money shippingCost(Money subtotal) {
        throw new UnsupportedOperationException("TODO: StandardShipping");
    }
}
