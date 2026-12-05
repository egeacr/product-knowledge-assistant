package kata.week01.cart;

import static org.assertj.core.api.Assertions.assertThat;

import kata.week01.money.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ShippingTest {

    @Test
    @DisplayName("standard shipping is 50.00, free from 500.00")
    void standardShipping() {
        ShippingPolicy policy = new StandardShipping();

        assertThat(policy.shippingCost(Money.of("499.99", "TRY")).amount()).isEqualByComparingTo("50.00");
        assertThat(policy.shippingCost(Money.of("500.00", "TRY")).amount()).isEqualByComparingTo("0");
        assertThat(policy.shippingCost(Money.of("100", "EUR")).currency()).isEqualTo("EUR");
    }

    @Test
    @DisplayName("express shipping is always 120.00")
    void expressShipping() {
        ShippingPolicy policy = new ExpressShipping();

        assertThat(policy.shippingCost(Money.of("100", "TRY")).amount()).isEqualByComparingTo("120.00");
        assertThat(policy.shippingCost(Money.of("10000", "TRY")).amount()).isEqualByComparingTo("120.00");
    }
}
