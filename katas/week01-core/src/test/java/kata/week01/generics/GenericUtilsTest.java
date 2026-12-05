package kata.week01.generics;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import kata.week01.money.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GenericUtilsTest {

    @Test
    @DisplayName("maxOf works for any Comparable type")
    void maxOf() {
        assertThat(GenericUtils.maxOf(List.of(3, 7, 2))).isEqualTo(7);
        assertThat(GenericUtils.maxOf(List.of("pear", "apple", "zucchini"))).isEqualTo("zucchini");
        assertThat(GenericUtils.maxOf(List.of(Money.of("10", "TRY"), Money.of("30", "TRY"), Money.of("20", "TRY"))))
                .hasToString("30.00 TRY");
        assertThatThrownBy(() -> GenericUtils.maxOf(List.<Integer>of())).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("copyAll copies Integers into a List<Number> (PECS)")
    void copyAll() {
        List<Integer> source = List.of(1, 2);
        List<Number> target = new ArrayList<>(List.of(0.5));

        GenericUtils.copyAll(source, target);

        assertThat(target).containsExactly(0.5, 1, 2);
    }
}
