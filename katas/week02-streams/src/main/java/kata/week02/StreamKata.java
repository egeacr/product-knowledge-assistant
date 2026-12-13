package kata.week02;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Week 2 — Stream API kata.
 *
 * <p>Rules:
 * <ul>
 *   <li>Solve every method with a single stream pipeline (no for loops).</li>
 *   <li>Never mutate the input list.</li>
 *   <li>Prefer method references ({@code Product::price}) where they read better than lambdas.</li>
 * </ul>
 *
 * <p>Run {@code StreamKataTest} and make the tests green one by one (red → green).
 */
public final class StreamKata {

    private StreamKata() {
    }

    // ---------- Part 1: filter / map / sorted / limit / reduce ----------

    /**
     * 1. Products that are in stock ({@code stock > 0}), in their original order.
     * <p>TS hint: {@code products.filter(p => p.stock > 0)}
     */
    public static List<Product> inStock(List<Product> products) {
        return products.stream().filter(p -> p.stock()> 0).toList();
    }

    /**
     * 2. All product names, sorted alphabetically.
     * <p>TS hint: {@code products.map(p => p.name).sort()}
     */
    public static List<String> namesSorted(List<Product> products) {
        return products.stream().map(Product::name).sorted().toList();
    }

    /**
     * 3. The 3 most expensive products, most expensive first.
     * <p>Hint: look at {@code Comparator.comparing(...)} and {@code .reversed()}.
     */
    public static List<Product> top3MostExpensive(List<Product> products) {
        return products.stream().sorted(Comparator.comparing(Product::price).reversed()).limit(3).toList();
    }

    /**
     * 4. Total stock value: sum of {@code price * stock} for every product.
     * <p>BigDecimal is immutable: {@code a.add(b)} returns a new object.
     */
    public static BigDecimal totalStockValue(List<Product> products) {
        throw new UnsupportedOperationException("TODO: kata 4");
    }

    /**
     * 5. Average rating of all products. Returns {@code 0.0} for an empty list.
     */
    public static double averageRating(List<Product> products) {
        throw new UnsupportedOperationException("TODO: kata 5");
    }

    /**
     * 6. The cheapest product of the given category that is IN STOCK.
     * Empty Optional if there is none.
     */
    public static Optional<Product> cheapestInStock(List<Product> products, String category) {
        throw new UnsupportedOperationException("TODO: kata 6");
    }

    // ---------- Part 2: Collectors ----------

    /** 7. Number of products per category. */
    public static Map<String, Long> countByCategory(List<Product> products) {
        throw new UnsupportedOperationException("TODO: kata 7");
    }

    /** 8. Products grouped by category (original order inside each group). */
    public static Map<String, List<Product>> groupByCategory(List<Product> products) {
        throw new UnsupportedOperationException("TODO: kata 8");
    }

    /** 9. The most expensive product of each category. */
    public static Map<String, Product> mostExpensiveByCategory(List<Product> products) {
        throw new UnsupportedOperationException("TODO: kata 9");
    }

    /** 10. All tags of all products: no duplicates, sorted alphabetically. */
    public static List<String> allTags(List<Product> products) {
        throw new UnsupportedOperationException("TODO: kata 10");
    }

    /** 11. Is there any out-of-stock product in the given category? */
    public static boolean hasOutOfStock(List<Product> products, String category) {
        throw new UnsupportedOperationException("TODO: kata 11");
    }

    /**
     * 12. Split products by price: {@code true} → price &gt;= threshold, {@code false} → price &lt; threshold.
     * <p>Careful: compare BigDecimals with {@code compareTo}, not {@code equals}.
     */
    public static Map<Boolean, List<Product>> partitionByPrice(List<Product> products, BigDecimal threshold) {
        throw new UnsupportedOperationException("TODO: kata 12");
    }

    /**
     * 13. Names of the products in the given category, sorted alphabetically and joined with ", ".
     * Returns an empty string if the category has no products.
     */
    public static String joinedNames(List<Product> products, String category) {
        throw new UnsupportedOperationException("TODO: kata 13");
    }

    /** 14. Average price per category, as double. */
    public static Map<String, Double> averagePriceByCategory(List<Product> products) {
        throw new UnsupportedOperationException("TODO: kata 14");
    }

    /**
     * 15. Pagination: sort products by price ascending and return the requested page.
     * {@code page} is 0-based. A page beyond the end returns an empty list.
     * <p>This is exactly what a {@code GET /products?page=1&size=3} endpoint does.
     */
    public static List<Product> page(List<Product> products, int page, int size) {
        throw new UnsupportedOperationException("TODO: kata 15");
    }
}
