package kata.week02.discount;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DiscountKataTest {

    @Test
    @DisplayName("Percentage discount is applied and rounded HALF_UP to 2 decimals")
    void percentage() {
        assertThat(DiscountKata.apply(new BigDecimal("1500.00"), new Discount.Percentage(20)))
                .isEqualByComparingTo("1200.00");

        // 99.99 * 0.85 = 84.9915 → 84.99 (exact scale 2)
        assertThat(DiscountKata.apply(new BigDecimal("99.99"), new Discount.Percentage(15)))
                .isEqualTo(new BigDecimal("84.99"));
    }

    @Test
    @DisplayName("Fixed discount subtracts the amount")
    void fixed() {
        assertThat(DiscountKata.apply(new BigDecimal("1500"), new Discount.Fixed(new BigDecimal("200"))))
                .isEqualByComparingTo("1300");
    }

    @Test
    @DisplayName("Fixed discount never makes the price negative")
    void fixedNeverNegative() {
        assertThat(DiscountKata.apply(new BigDecimal("150"), new Discount.Fixed(new BigDecimal("200"))))
                .isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("No discount returns the same price")
    void none() {
        assertThat(DiscountKata.apply(new BigDecimal("750.50"), new Discount.None()))
                .isEqualByComparingTo("750.50");
    }

    @Test
    @DisplayName("Percentage record rejects values outside 0..100")
    void percentageValidation() {
        assertThatThrownBy(() -> new Discount.Percentage(150)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Discount.Percentage(-1)).isInstanceOf(IllegalArgumentException.class);
        assertThatCode(() -> new Discount.Percentage(0)).doesNotThrowAnyException();
        assertThatCode(() -> new Discount.Percentage(100)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("describe gives a label for every discount type")
    void describe() {
        assertThat(DiscountKata.describe(new Discount.Percentage(20))).isEqualTo("20% off");
        assertThat(DiscountKata.describe(new Discount.Fixed(new BigDecimal("200")))).isEqualTo("200 TL off");
        assertThat(DiscountKata.describe(new Discount.None())).isEqualTo("no discount");
    }
}
