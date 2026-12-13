package kata.week02;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.joining;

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


    public static List<Product> inStock(List<Product> products) {
        return products.stream().filter(p -> p.stock() > 0).toList();
    }

    public static List<String> namesSorted(List<Product> products) {
        return products.stream().map(Product::name).sorted().toList();
    }

    public static List<Product> top3MostExpensive(List<Product> products) {
        return products.stream().sorted(Comparator.comparing(Product::price).reversed()).limit(3).toList();
    }

    public static BigDecimal totalStockValue(List<Product> products) {
        return products.stream()
                .map(p -> p.price().multiply(BigDecimal.valueOf(p.stock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    public static double averageRating(List<Product> products) {
        return products.stream().mapToDouble(Product::rating).average().orElse(0.0);
    }

    /**
     * 6. The cheapest product of the given category that is IN STOCK.
     * Empty Optional if there is none.
     */
    public static Optional<Product> cheapestInStock(List<Product> products, String category) {
        return products
                .stream()
                .filter(p -> p.category().equals(category) && p.stock() > 0)
                .min(Comparator.comparing(Product::price));
    }

    // ---------- Part 2: Collectors ----------

    /**
     * 7. Number of products per category.
     */
    public static Map<String, Long> countByCategory(List<Product> products) {
        return products
                .stream()
                .collect(Collectors.groupingBy(Product::category, Collectors.counting()));
    }

    /**
     * 8. Products grouped by category (original order inside each group).
     */
    public static Map<String, List<Product>> groupByCategory(List<Product> products) {
        return products
                .stream()
                .collect(Collectors.groupingBy(Product::category));
    }

    /**
     * 9. The most expensive product of each category.
     */
    public static Map<String, Product> mostExpensiveByCategory(List<Product> products) {
        return products
                .stream()
                .collect(
                        Collectors
                                .toMap(Product::category, p -> p, (a, b) -> a.price().compareTo(b.price()) >= 0 ? a : b));
    }

    /**
     * 10. All tags of all products: no duplicates, sorted alphabetically.
     */
    public static List<String> allTags(List<Product> products) {
        return products.stream().flatMap(p -> p.tags().stream()).distinct().sorted().toList();
    }

    /**
     * 11. Is there any out-of-stock product in the given category?
     */
    public static boolean hasOutOfStock(List<Product> products, String category) {
        return products
                .stream()
                .anyMatch(p -> p.category().equals(category) && p.stock() == 0);
    }

    public static Map<Boolean, List<Product>> partitionByPrice(List<Product> products, BigDecimal threshold) {
        return products.stream()
                .collect(Collectors.partitioningBy(p -> p.price().compareTo(threshold) >= 0));
    }

    /**
     * 13. Names of the products in the given category, sorted alphabetically and joined with ", ".
     * Returns an empty string if the category has no products.
     */
    public static String joinedNames(List<Product> products, String category) {
        return products.stream()
                .filter(p -> p.category().equals(category)).map(Product::name).sorted().collect(joining(", "));
    }

    /**
     * 14. Average price per category, as double.
     */
    public static Map<String, Double> averagePriceByCategory(List<Product> products) {
        return products
                .stream()
                .collect(Collectors.groupingBy(Product::category, Collectors.averagingDouble(p-> p.price().doubleValue())));
    }

    /**
     * 15. Pagination: sort products by price ascending and return the requested page.
     * {@code page} is 0-based. A page beyond the end returns an empty list.
     * <p>This is exactly what a {@code GET /products?page=1&size=3} endpoint does.
     */
    public static List<Product> page(List<Product> products, int page, int size) {
        return products.stream().sorted(Comparator.comparing(Product::price)).skip(page*size).limit(size).toList();
    }
}
