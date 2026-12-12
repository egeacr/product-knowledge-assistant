package kata.week01.cart;

import java.util.*;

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
    private static final class Line {
    private final Money unitPrice;
    private int quantity;

    private Line(Money unitPrice, int quantity) {
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }
    }

    private final ShippingPolicy shippingPolicy;
    private final Map<String, Line> lines = new LinkedHashMap<>();
    private CartStatus status = CartStatus.OPEN;

    public Cart(ShippingPolicy shippingPolicy) {
        this.shippingPolicy = Objects.requireNonNull(shippingPolicy);
    }

    public CartStatus status() {
        return status;
    }

    /**
     * Adds a product line. If the SKU is already in the cart, the quantities are merged.
     * <ul>
     *   <li>quantity &lt;= 0 → {@link IllegalArgumentException}</li>
     *   <li>cart is already checked out → {@link IllegalStateException}</li>
     * </ul>
     */
    public void add(String sku, Money unitPrice, int quantity) {
        if( status != CartStatus.OPEN) {
            throw new IllegalStateException("Cart is already checked out");
        }
        if( quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        Line existing = lines.get(sku);
        if(existing == null) {
            lines.put(sku, new Line(unitPrice, quantity));
        }
        else {
            existing.quantity += quantity;
        }
    }

    /** Removes the whole line. Unknown SKU → {@link java.util.NoSuchElementException}. */
    public void remove(String sku) {
        if(lines.remove(sku) == null) {
            throw new NoSuchElementException("SKU not in cart: " + sku);
        }
    }

    /** Quantity of the SKU, 0 if it is not in the cart. */
    public int quantityOf(String sku) {
        Line line = lines.get(sku);
        return line == null ? 0 : line.quantity;
    }

    /** SKU → quantity, in insertion order, unmodifiable. */
    public Map<String, Integer> lines() {
        Map<String, Integer> result = new LinkedHashMap<>();
        for(Map.Entry<String, Line> entry : lines.entrySet()) {
            result.put(entry.getKey(), entry.getValue().quantity);
        }
        return Collections.unmodifiableMap(result);
    }

    /** Sum of unitPrice × quantity for all lines. Empty cart → 0.00 TRY. */
    public Money subtotal() {
        Money sum = Money.zero("TRY");
        for(Line line: lines.values()) {
            sum = sum.add(line.unitPrice.multiply(line.quantity));
        }
        return sum;
    }

    /** subtotal + shipping cost (calculated by the shipping policy). */
    public Money total() {
        Money subtotal = subtotal();
        return subtotal.add(shippingPolicy.shippingCost(subtotal));
    }

    /**
     * OPEN → CHECKED_OUT.
     * Empty cart, or already checked out → {@link IllegalStateException}.
     */
    public void checkout() {
        if(status != CartStatus.OPEN){
            throw new IllegalStateException("Cart is already checked out");
        }
        if(lines.isEmpty()) {
            throw new IllegalStateException("Cannot check out an empty cart");
        }
        status = CartStatus.CHECKED_OUT;
    }


}
