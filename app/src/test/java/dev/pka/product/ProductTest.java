package dev.pka.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ProductTest {

    private static Product product(String id, String price, int stock, double rating) {
        return new Product(id, "Laptop Bag", Category.ACCESSORIES, new BigDecimal(price), stock, rating, "A bag.");
    }

    @Test
    @DisplayName("a valid product exposes its fields through getters")
    void createsValidProduct() {
        Product p = new Product("P1", "Laptop Bag", Category.ACCESSORIES, new BigDecimal("450.00"), 25, 4.0, "A bag.");

        assertThat(p.getId()).isEqualTo("P1");
        assertThat(p.getName()).isEqualTo("Laptop Bag");
        assertThat(p.getCategory()).isEqualTo(Category.ACCESSORIES);
        assertThat(p.getPrice()).isEqualByComparingTo("450");
        assertThat(p.getStock()).isEqualTo(25);
        assertThat(p.getRating()).isEqualTo(4.0);
        assertThat(p.getDescription()).isEqualTo("A bag.");
        assertThat(p.isInStock()).isTrue();
        assertThat(product("P2", "10", 0, 4.0).isInStock()).isFalse();
    }

    @Test
    @DisplayName("an invalid product cannot be created")
    void rejectsInvalidProducts() {
        BigDecimal price = new BigDecimal("10");
        assertThatThrownBy(() -> new Product(" ", "Bag", Category.HOME, price, 1, 4.0, "d")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Product(null, "Bag", Category.HOME, price, 1, 4.0, "d")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Product("P1", "", Category.HOME, price, 1, 4.0, "d")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Product("P1", "Bag", null, price, 1, 4.0, "d")).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Product("P1", "Bag", Category.HOME, null, 1, 4.0, "d")).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> product("P1", "-0.01", 1, 4.0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> product("P1", "10", -1, 4.0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> product("P1", "10", 1, 5.1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> product("P1", "10", 1, -0.1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("equality is based on id only (entity)")
    void equalityById() {
        Product original = product("P1", "450.00", 25, 4.0);
        Product priceChanged = product("P1", "399.00", 3, 4.5);

        assertThat(original).isEqualTo(priceChanged);
        assertThat(original.hashCode()).isEqualTo(priceChanged.hashCode());
        assertThat(original).isNotEqualTo(product("P2", "450.00", 25, 4.0));

        Set<Product> set = new HashSet<>();
        set.add(original);
        set.add(priceChanged);
        assertThat(set).hasSize(1);
    }

    @Test
    @DisplayName("Category.fromString is case-insensitive and rejects unknown values")
    void categoryFromString() {
        assertThat(Category.fromString("sports")).isEqualTo(Category.SPORTS);
        assertThat(Category.fromString(" Home ")).isEqualTo(Category.HOME);
        assertThatThrownBy(() -> Category.fromString("BOOKS"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Unknown category: BOOKS");
        assertThatThrownBy(() -> Category.fromString(null)).isInstanceOf(IllegalArgumentException.class);
    }
}
