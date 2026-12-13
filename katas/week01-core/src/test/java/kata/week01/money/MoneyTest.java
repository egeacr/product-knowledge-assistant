package kata.week01.money;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    @DisplayName("stores amount with scale 2 and prints as '10.50 TRY'")
    void createsWithScaleTwo() {
        Money money = Money.of("10.5", "TRY");

        assertThat(money.amount()).isEqualTo(new BigDecimal("10.50"));
        assertThat(money.currency()).isEqualTo("TRY");
        assertThat(money).hasToString("10.50 TRY");
        assertThat(new Money(new BigDecimal("3.456"), "EUR").amount()).isEqualTo(new BigDecimal("3.46"));
        assertThat(Money.zero("TRY").amount()).isEqualTo(new BigDecimal("0.00"));
    }

    @Test
    @DisplayName("rejects negative amounts, nulls and invalid currency codes")
    void rejectsInvalidInput() {
        assertThatThrownBy(() -> Money.of("-1", "TRY")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Money(null, "TRY")).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Money(BigDecimal.ONE, null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> Money.of("1", "try")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Money.of("1", "TR")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("add returns a new instance and leaves the original unchanged")
    void addReturnsNewInstance() {
        Money ten = Money.of("10.00", "TRY");

        Money sum = ten.add(Money.of("5.25", "TRY"));

        assertThat(sum.amount()).isEqualByComparingTo("15.25");
        assertThat(ten.amount()).isEqualByComparingTo("10.00");
        assertThat(sum).isNotSameAs(ten);
    }

    @Test
    @DisplayName("add rejects a different currency with a clear message")
    void addRejectsDifferentCurrency() {
        assertThatThrownBy(() -> Money.of("10", "TRY").add(Money.of("1", "EUR")))
                .isInstanceOf(CurrencyMismatchException.class)
                .hasMessage("Currency mismatch: expected TRY but was EUR");
    }

    @Test
    @DisplayName("multiply multiplies by a non-negative quantity")
    void multiply() {
        assertThat(Money.of("19.99", "TRY").multiply(3).amount()).isEqualByComparingTo("59.97");
        assertThat(Money.of("19.99", "TRY").multiply(0).amount()).isEqualByComparingTo("0");
        assertThatThrownBy(() -> Money.of("19.99", "TRY").multiply(-1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("equals/hashCode: value equality, works in a HashSet")
    void equalsAndHashCode() {
        Money a = Money.of("10", "TRY");
        Money b = Money.of("10.00", "TRY");

        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
        assertThat(a).isNotEqualTo(Money.of("10", "EUR"));
        assertThat(a).isNotEqualTo(Money.of("11", "TRY"));
        assertThat(a).isNotEqualTo(null);
        assertThat(a).isNotEqualTo("10.00 TRY");

        Set<Money> set = new HashSet<>();
        set.add(a);
        set.add(b);
        assertThat(set).hasSize(1);
    }

    @Test
    @DisplayName("compareTo orders by amount and only within the same currency")
    void comparison() {
        assertThat(Money.of("20", "TRY").isGreaterThan(Money.of("10", "TRY"))).isTrue();
        assertThat(Money.of("10", "TRY").isGreaterThan(Money.of("10.00", "TRY"))).isFalse();

        List<Money> list = new ArrayList<>(List.of(Money.of("30", "TRY"), Money.of("10", "TRY"), Money.of("20", "TRY")));
        Collections.sort(list);
        assertThat(list).extracting(Money::toString).containsExactly("10.00 TRY", "20.00 TRY", "30.00 TRY");

        assertThatThrownBy(() -> Money.of("1", "TRY").compareTo(Money.of("1", "EUR")))
                .isInstanceOf(CurrencyMismatchException.class);
    }


}
