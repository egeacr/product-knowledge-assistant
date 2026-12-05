package kata.week01.cart;

import kata.week01.money.Money;

/**
 * Part 2 — A strategy for calculating shipping cost.
 *
 * <p>{@link Cart} depends on this interface, not on a concrete class. That is "programming to an interface":
 * new shipping rules can be added without touching Cart, and tests can pass in a fake policy.
 * This is exactly what Spring's dependency injection builds on.
 *
 * <p>Notice: this interface has a single abstract method. That makes it a "functional interface",
 * so it can also be implemented with a lambda (see {@code CartTest}). More on that in week 2.
 */
public interface ShippingPolicy {

    /** Shipping cost for the given cart subtotal, in the same currency as the subtotal. */
    Money shippingCost(Money subtotal);
}
