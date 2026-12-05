package kata.week01.cart;

import kata.week01.money.Money;

/** Express shipping: always 120.00, whatever the subtotal. Use the currency of the subtotal. */
public class ExpressShipping implements ShippingPolicy {

    @Override
    public Money shippingCost(Money subtotal) {
        throw new UnsupportedOperationException("TODO: ExpressShipping");
    }
}
