package kata.week01.cart;

import java.util.*;

import kata.week01.money.Money;


public class Cart {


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


    public void add(String sku, Money unitPrice, int quantity) {
        requireOpen();
        if( quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        Line existing = lines.get(sku);
        if(existing == null) {
            lines.put(sku, new Line(unitPrice, quantity));
        }
        else {
            if(!existing.unitPrice.equals(unitPrice)){
                throw new IllegalArgumentException();
            }
            existing.quantity += quantity;
        }
    }

    public void remove(String sku) {
        requireOpen();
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
        requireOpen();
        if(lines.isEmpty()) {
            throw new IllegalStateException("Cannot check out an empty cart");
        }
        status = CartStatus.CHECKED_OUT;
    }


    public void requireOpen() {
        if(status != CartStatus.OPEN) {
            throw new IllegalStateException("Cart is already checked out");
        }
    }


}
