package kata.week01.cart;

import kata.week01.money.Money;

import java.math.BigDecimal;

/** Express shipping: always 120.00, whatever the subtotal. Use the currency of the subtotal. */
public class ExpressShipping implements ShippingPolicy {

    private static final BigDecimal FEE = new BigDecimal("120.00");
    @Override
    public Money shippingCost(Money subtotal) {
        return new Money(FEE, subtotal.currency());
    }
}
