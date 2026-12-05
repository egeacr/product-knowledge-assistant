package kata.week02;

import static kata.week02.ProductFixtures.ALL;
import static kata.week02.ProductFixtures.CAMPING_TENT;
import static kata.week02.ProductFixtures.RUNNING_SHOES;
import static kata.week02.ProductFixtures.SMART_WATCH;
import static kata.week02.ProductFixtures.THERMOS;
import static kata.week02.ProductFixtures.WIRELESS_HEADPHONES;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;
import static org.assertj.core.api.Assertions.within;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StreamKataTest {

    @Test
    @DisplayName("1. inStock keeps products with stock > 0 in original order")
    void inStock() {
        assertThat(StreamKata.inStock(ALL))
                .extracting(Product::id)
                .containsExactly("p1", "p3", "p4", "p5", "p7", "p8");
    }

    @Test
    @DisplayName("2. namesSorted returns all names alphabetically")
    void namesSorted() {
        assertThat(StreamKata.namesSorted(ALL)).containsExactly(
                "Camping Tent", "Laptop Bag", "Mechanical Keyboard", "Running Shoes",
                "Smart Watch", "Thermos", "Wireless Headphones", "Yoga Mat");
    }

    @Test
    @DisplayName("3. top3MostExpensive returns the 3 most expensive, descending")
    void top3MostExpensive() {
        assertThat(StreamKata.top3MostExpensive(ALL))
                .extracting(Product::id)
                .containsExactly("p8", "p2", "p4");
    }

    @Test
    @DisplayName("4. totalStockValue sums price * stock")
    void totalStockValue() {
        assertThat(StreamKata.totalStockValue(ALL)).isEqualByComparingTo("94950");
        assertThat(StreamKata.totalStockValue(List.of())).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("5. averageRating averages all ratings, 0.0 for empty list")
    void averageRating() {
        assertThat(StreamKata.averageRating(ALL)).isCloseTo(4.3625, within(0.0001));
        assertThat(StreamKata.averageRating(List.of())).isZero();
    }

    @Test
    @DisplayName("6. cheapestInStock ignores out-of-stock products")
    void cheapestInStock() {
        // Yoga Mat is cheaper but out of stock
        assertThat(StreamKata.cheapestInStock(ALL, "Sports")).contains(RUNNING_SHOES);
        // Smart Watch is out of stock, Wireless Headphones is cheaper than Mechanical Keyboard
        assertThat(StreamKata.cheapestInStock(ALL, "Electronics")).contains(WIRELESS_HEADPHONES);
        assertThat(StreamKata.cheapestInStock(ALL, "Books")).isEmpty();
    }

    @Test
    @DisplayName("7. countByCategory counts products per category")
    void countByCategory() {
        assertThat(StreamKata.countByCategory(ALL)).containsOnly(
                entry("Electronics", 3L),
                entry("Accessories", 2L),
                entry("Sports", 3L));
    }

    @Test
    @DisplayName("8. groupByCategory groups and keeps original order inside groups")
    void groupByCategory() {
        Map<String, List<Product>> result = StreamKata.groupByCategory(ALL);

        assertThat(result).containsOnlyKeys("Electronics", "Accessories", "Sports");
        assertThat(result.get("Electronics")).extracting(Product::id).containsExactly("p1", "p2", "p4");
        assertThat(result.get("Accessories")).extracting(Product::id).containsExactly("p3", "p7");
        assertThat(result.get("Sports")).extracting(Product::id).containsExactly("p5", "p6", "p8");
    }

    @Test
    @DisplayName("9. mostExpensiveByCategory finds the max price per category")
    void mostExpensiveByCategory() {
        assertThat(StreamKata.mostExpensiveByCategory(ALL)).containsOnly(
                entry("Electronics", SMART_WATCH),
                entry("Accessories", THERMOS),
                entry("Sports", CAMPING_TENT));
    }

    @Test
    @DisplayName("10. allTags returns distinct tags alphabetically")
    void allTags() {
        assertThat(StreamKata.allTags(ALL)).containsExactly(
                "audio", "bag", "bluetooth", "camping", "gaming", "keyboard", "kitchen",
                "laptop", "outdoor", "running", "shoes", "wearable", "yoga");
    }

    @Test
    @DisplayName("11. hasOutOfStock checks a single category")
    void hasOutOfStock() {
        assertThat(StreamKata.hasOutOfStock(ALL, "Electronics")).isTrue();
        assertThat(StreamKata.hasOutOfStock(ALL, "Accessories")).isFalse();
        assertThat(StreamKata.hasOutOfStock(ALL, "Books")).isFalse();
    }

    @Test
    @DisplayName("12. partitionByPrice splits at threshold (threshold itself counts as true)")
    void partitionByPrice() {
        Map<Boolean, List<Product>> result = StreamKata.partitionByPrice(ALL, new BigDecimal("1000"));

        assertThat(result.get(true)).extracting(Product::id).containsExactly("p1", "p2", "p4", "p5", "p8");
        assertThat(result.get(false)).extracting(Product::id).containsExactly("p3", "p6", "p7");

        // 1500.00 vs 1500 → same value, different scale. Only compareTo treats them as equal.
        Map<Boolean, List<Product>> edge = StreamKata.partitionByPrice(ALL, new BigDecimal("1500"));
        assertThat(edge.get(true)).extracting(Product::id).contains("p1");
    }

    @Test
    @DisplayName("13. joinedNames sorts and joins names, empty string for unknown category")
    void joinedNames() {
        assertThat(StreamKata.joinedNames(ALL, "Electronics"))
                .isEqualTo("Mechanical Keyboard, Smart Watch, Wireless Headphones");
        assertThat(StreamKata.joinedNames(ALL, "Books")).isEmpty();
    }

    @Test
    @DisplayName("14. averagePriceByCategory averages price per category")
    void averagePriceByCategory() {
        Map<String, Double> result = StreamKata.averagePriceByCategory(ALL);

        assertThat(result).containsOnlyKeys("Electronics", "Accessories", "Sports");
        assertThat(result.get("Electronics")).isCloseTo(2266.67, within(0.01));
        assertThat(result.get("Accessories")).isCloseTo(525.0, within(0.01));
        assertThat(result.get("Sports")).isCloseTo(2116.67, within(0.01));
    }

    @Test
    @DisplayName("15. page sorts by price ascending and slices pages")
    void page() {
        assertThat(StreamKata.page(ALL, 0, 3)).extracting(Product::id).containsExactly("p6", "p3", "p7");
        assertThat(StreamKata.page(ALL, 1, 3)).extracting(Product::id).containsExactly("p1", "p5", "p4");
        assertThat(StreamKata.page(ALL, 2, 3)).extracting(Product::id).containsExactly("p2", "p8");
        assertThat(StreamKata.page(ALL, 3, 3)).isEmpty();
    }

    @Test
    @DisplayName("Bonus: no method mutates the input list")
    void inputIsNotMutated() {
        List<Product> input = new ArrayList<>(ALL);
        StreamKata.namesSorted(input);
        StreamKata.top3MostExpensive(input);
        StreamKata.page(input, 0, 3);

        assertThat(input).containsExactlyElementsOf(ALL);
    }
}
