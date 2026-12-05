package kata.week02;

import java.math.BigDecimal;
import java.util.List;

/** Shared test data. Do not change it: the expected values in the tests depend on it. */
final class ProductFixtures {

    static final Product WIRELESS_HEADPHONES = product("p1", "Wireless Headphones", "Electronics", "1500.00", 10, 4.5, "audio", "bluetooth");
    static final Product SMART_WATCH = product("p2", "Smart Watch", "Electronics", "3200.00", 0, 4.2, "wearable", "bluetooth");
    static final Product LAPTOP_BAG = product("p3", "Laptop Bag", "Accessories", "450.00", 25, 4.0, "bag", "laptop");
    static final Product MECHANICAL_KEYBOARD = product("p4", "Mechanical Keyboard", "Electronics", "2100.00", 5, 4.8, "keyboard", "gaming");
    static final Product RUNNING_SHOES = product("p5", "Running Shoes", "Sports", "1800.00", 12, 4.6, "shoes", "running");
    static final Product YOGA_MAT = product("p6", "Yoga Mat", "Sports", "350.00", 0, 4.1, "yoga");
    static final Product THERMOS = product("p7", "Thermos", "Accessories", "600.00", 40, 4.3, "kitchen", "camping");
    static final Product CAMPING_TENT = product("p8", "Camping Tent", "Sports", "4200.00", 3, 4.4, "camping", "outdoor");

    static final List<Product> ALL = List.of(
            WIRELESS_HEADPHONES, SMART_WATCH, LAPTOP_BAG, MECHANICAL_KEYBOARD,
            RUNNING_SHOES, YOGA_MAT, THERMOS, CAMPING_TENT);

    private ProductFixtures() {
    }

    private static Product product(String id, String name, String category, String price,
                                   int stock, double rating, String... tags) {
        return new Product(id, name, category, new BigDecimal(price), stock, rating, List.of(tags));
    }
}
