package kata.week01.cart;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

import java.util.Map;
import java.util.NoSuchElementException;
import kata.week01.money.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CartTest {

    private static Money tl(String amount) {
        return Money.of(amount, "TRY");
    }

    @Test
    @DisplayName("a new cart is OPEN and empty")
    void newCartIsEmptyAndOpen() {
        Cart cart = new Cart(new StandardShipping());

        assertThat(cart.status()).isEqualTo(CartStatus.OPEN);
        assertThat(cart.subtotal().amount()).isEqualByComparingTo("0");
        assertThat(cart.subtotal().currency()).isEqualTo("TRY");
        assertThat(cart.lines()).isEmpty();
    }

    @Test
    @DisplayName("subtotal sums unit price x quantity")
    void subtotalSumsLines() {
        Cart cart = new Cart(new StandardShipping());
        cart.add("A", tl("100.00"), 2);
        cart.add("B", tl("50.00"), 1);

        assertThat(cart.subtotal().amount()).isEqualByComparingTo("250.00");
    }

    @Test
    @DisplayName("adding the same SKU again merges the quantity")
    void sameSkuMergesQuantity() {
        Cart cart = new Cart(new StandardShipping());
        cart.add("A", tl("100.00"), 1);
        cart.add("A", tl("100.00"), 2);

        assertThat(cart.quantityOf("A")).isEqualTo(3);
        assertThat(cart.quantityOf("UNKNOWN")).isZero();
        assertThat(cart.lines()).hasSize(1);
    }

    @Test
    @DisplayName("unit prices must be equal for same product")
    void addSameSkuWithDifferentPriceFails(){
        Cart cart = new Cart(new StandardShipping());
        cart.add("A", tl("100.00"), 1);

        assertThatThrownBy(() -> cart.add("A", tl("200.00"), 1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("quantity must be positive")
    void rejectsNonPositiveQuantity() {
        Cart cart = new Cart(new StandardShipping());

        assertThatThrownBy(() -> cart.add("A", tl("10"), 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> cart.add("A", tl("10"), -1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("lines() keeps insertion order and cannot be modified from outside")
    void linesAreUnmodifiableAndOrdered() {
        Cart cart = new Cart(new StandardShipping());
        cart.add("B", tl("10"), 1);
        cart.add("A", tl("20"), 2);

        Map<String, Integer> lines = cart.lines();

        assertThat(lines.keySet()).containsExactly("B", "A");
        assertThat(lines).containsOnly(entry("B", 1), entry("A", 2));
        assertThatThrownBy(() -> lines.put("C", 1)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("remove deletes the line, unknown SKU fails")
    void removeLine() {
        Cart cart = new Cart(new StandardShipping());
        cart.add("A", tl("10"), 1);

        cart.remove("A");

        assertThat(cart.quantityOf("A")).isZero();
        assertThatThrownBy(() -> cart.remove("A")).isInstanceOf(NoSuchElementException.class);
    }


    @Test
    @DisplayName("total = subtotal + standard shipping (free from 500)")
    void totalWithStandardShipping() {
        Cart cart = new Cart(new StandardShipping());
        cart.add("A", tl("100.00"), 2);
        cart.add("B", tl("50.00"), 1);

        assertThat(cart.total().amount()).isEqualByComparingTo("300.00");

        cart.add("C", tl("250.00"), 1);
        assertThat(cart.total().amount()).isEqualByComparingTo("500.00");
    }

    @Test
    @DisplayName("any ShippingPolicy can be injected, even a lambda")
    void totalWithOtherPolicies() {
        Cart express = new Cart(new ExpressShipping());
        express.add("A", tl("100.00"), 1);
        assertThat(express.total().amount()).isEqualByComparingTo("220.00");

        // A lambda works because ShippingPolicy has exactly one abstract method (week 2 topic).
        Cart freeShipping = new Cart(subtotal -> Money.zero("TRY"));
        freeShipping.add("A", tl("100.00"), 1);
        assertThat(freeShipping.total().amount()).isEqualByComparingTo("100.00");
    }

    @Test
    @DisplayName("checkout: OPEN → CHECKED_OUT, then the cart is locked")
    void checkoutLifecycle() {
        Cart cart = new Cart(new StandardShipping());
        assertThatThrownBy(cart::checkout).isInstanceOf(IllegalStateException.class);

        cart.add("A", tl("10"), 1);
        cart.checkout();

        assertThat(cart.status()).isEqualTo(CartStatus.CHECKED_OUT);
        assertThatThrownBy(() -> cart.add("B", tl("10"), 1)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(cart::checkout).isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("remove fails after checkout")
    void removeAfterCheckoutFails() {
        Cart cart = new Cart(new StandardShipping());
        cart.add("A", tl("10"), 1);

        cart.checkout();

        assertThatThrownBy(() -> cart.remove("A")).isInstanceOf(IllegalStateException.class);


    }
}
