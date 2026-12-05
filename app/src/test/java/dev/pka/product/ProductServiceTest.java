package dev.pka.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * A plain unit test: no Spring here. We create the objects with `new` ourselves.
 * That is the payoff of constructor injection: classes stay easy to test without any framework.
 */
class ProductServiceTest {

    private static final Product LAPTOP_BAG = product("P1", "Laptop Bag", Category.ACCESSORIES, "450.00", 25);
    private static final Product SLEEPING_BAG = product("P2", "Sleeping Bag", Category.SPORTS, "1100.00", 14);
    private static final Product YOGA_MAT = product("P3", "Yoga Mat", Category.SPORTS, "350.00", 0);
    private static final Product CAMPING_TENT = product("P4", "Camping Tent", Category.SPORTS, "4200.00", 3);
    private static final Product SUNGLASSES = product("P5", "Sunglasses", Category.ACCESSORIES, "900.00", 0);

    private ProductService service;

    private static Product product(String id, String name, Category category, String price, int stock) {
        return new Product(id, name, category, new BigDecimal(price), stock, 4.0, name + " description");
    }

    @BeforeEach
    void setUp() {
        ProductRepository repository = new InMemoryProductRepository();
        repository.saveAll(List.of(LAPTOP_BAG, SLEEPING_BAG, YOGA_MAT, CAMPING_TENT, SUNGLASSES));
        service = new ProductService(repository);
    }

    @Test
    @DisplayName("findAll returns every product in insertion order")
    void findAll() {
        assertThat(service.findAll()).containsExactly(LAPTOP_BAG, SLEEPING_BAG, YOGA_MAT, CAMPING_TENT, SUNGLASSES);
    }

    @Test
    @DisplayName("getById returns the product or throws ProductNotFoundException")
    void getById() {
        assertThat(service.getById("P3")).isEqualTo(YOGA_MAT);
        assertThatThrownBy(() -> service.getById("P999"))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("Product not found: P999");
    }

    @Test
    @DisplayName("searchByName is case-insensitive, blank query returns everything")
    void searchByName() {
        assertThat(service.searchByName("BAG")).containsExactly(LAPTOP_BAG, SLEEPING_BAG);
        assertThat(service.searchByName("tent")).containsExactly(CAMPING_TENT);
        assertThat(service.searchByName("guitar")).isEmpty();
        assertThat(service.searchByName("  ")).hasSize(5);
        assertThat(service.searchByName(null)).hasSize(5);
    }

    @Test
    @DisplayName("findByCategory filters by category")
    void findByCategory() {
        assertThat(service.findByCategory(Category.SPORTS)).containsExactly(SLEEPING_BAG, YOGA_MAT, CAMPING_TENT);
        assertThat(service.findByCategory(Category.HOME)).isEmpty();
    }

    @Test
    @DisplayName("cheapestInStock ignores products that are out of stock")
    void cheapestInStock() {
        // Yoga Mat is cheaper, but out of stock
        assertThat(service.cheapestInStock(Category.SPORTS)).contains(SLEEPING_BAG);
        // Sunglasses is out of stock
        assertThat(service.cheapestInStock(Category.ACCESSORIES)).contains(LAPTOP_BAG);
        assertThat(service.cheapestInStock(Category.HOME)).isEmpty();
    }

    @Test
    @DisplayName("saving a product with an existing id replaces it")
    void saveAllReplacesSameId() {
        ProductRepository repository = new InMemoryProductRepository();
        repository.saveAll(List.of(LAPTOP_BAG));
        repository.saveAll(List.of(product("P1", "Laptop Bag v2", Category.ACCESSORIES, "500.00", 1)));

        assertThat(repository.count()).isEqualTo(1);
        assertThat(repository.findById("P1")).get().extracting(Product::getName).isEqualTo("Laptop Bag v2");
        assertThat(repository.findAll()).isUnmodifiable();
    }
}
