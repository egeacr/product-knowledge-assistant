package kata.week01.cart;

import java.util.Map;
import kata.week01.money.Money;

/**
 * Part 2 — A shopping cart (works in TRY only).
 *
 * <p>Design hints:
 * <ul>
 *   <li>The shipping policy comes in through the constructor (constructor injection, by hand).</li>
 *   <li>Each line needs a unit price AND a quantity per SKU. Consider a {@code private static} nested class
 *       for a line, stored in a Map keyed by SKU.</li>
 *   <li>Lines must keep insertion order. Which Map implementation does that?</li>
 *   <li>Never hand out your internal collection: callers must not be able to modify the cart through {@link #lines()}.</li>
 * </ul>
 *
 * <p>Tests: {@code CartTest}.
 */
public class Cart {

    // TODO: fields (shipping policy, lines, status)

    public Cart(ShippingPolicy shippingPolicy) {
        throw new UnsupportedOperationException("TODO: Cart constructor");
    }

    /**
     * Adds a product line. If the SKU is already in the cart, the quantities are merged.
     * <ul>
     *   <li>quantity &lt;= 0 → {@link IllegalArgumentException}</li>
     *   <li>cart is already checked out → {@link IllegalStateException}</li>
     * </ul>
     */
    public void add(String sku, Money unitPrice, int quantity) {
        throw new UnsupportedOperationException("TODO: add");
    }

    /** Removes the whole line. Unknown SKU → {@link java.util.NoSuchElementException}. */
    public void remove(String sku) {
        throw new UnsupportedOperationException("TODO: remove");
    }

    /** Quantity of the SKU, 0 if it is not in the cart. */
    public int quantityOf(String sku) {
        throw new UnsupportedOperationException("TODO: quantityOf");
    }

    /** SKU → quantity, in insertion order, unmodifiable. */
    public Map<String, Integer> lines() {
        throw new UnsupportedOperationException("TODO: lines");
    }

    /** Sum of unitPrice × quantity for all lines. Empty cart → 0.00 TRY. */
    public Money subtotal() {
        throw new UnsupportedOperationException("TODO: subtotal");
    }

    /** subtotal + shipping cost (calculated by the shipping policy). */
    public Money total() {
        throw new UnsupportedOperationException("TODO: total");
    }

    /**
     * OPEN → CHECKED_OUT.
     * Empty cart, or already checked out → {@link IllegalStateException}.
     */
    public void checkout() {
        throw new UnsupportedOperationException("TODO: checkout");
    }

    public CartStatus status() {
        throw new UnsupportedOperationException("TODO: status");
    }
}
