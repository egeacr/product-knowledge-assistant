package dev.pka.product;

import java.math.BigDecimal;

/**
 * TODO (T1.2): A product in the catalog. An ENTITY: two products are equal when their ids are equal,
 * even if the price or stock changed. (Compare: Money in the kata is a value object.)
 *
 * <p>Why a normal class and not a record? A record's equals compares ALL fields, which is wrong for an entity.
 * You will decide this properly in week 2 (ADR-0001).
 *
 * <p>Why {@code getName()} and not {@code name()}? JavaBean naming. Jackson (JSON) and many Spring features
 * find properties through getters named {@code getX()} / {@code isX()} on normal classes.
 *
 * <p>Tests: {@code ProductTest}.
 */
public final class Product {

    // TODO: private final fields: id, name, category, price, stock, rating, description

    /**
     * Validation rules:
     * <ul>
     *   <li>id, name: null or blank → IllegalArgumentException</li>
     *   <li>category, price, description: null → NullPointerException (Objects.requireNonNull)</li>
     *   <li>price &lt; 0, stock &lt; 0 → IllegalArgumentException</li>
     *   <li>rating outside 0.0–5.0 → IllegalArgumentException</li>
     * </ul>
     */
    public Product(String id, String name, Category category, BigDecimal price,
                   int stock, double rating, String description) {
        throw new UnsupportedOperationException("TODO: T1.2 Product constructor");
    }

    public String getId() {
        throw new UnsupportedOperationException("TODO");
    }

    public String getName() {
        throw new UnsupportedOperationException("TODO");
    }

    public Category getCategory() {
        throw new UnsupportedOperationException("TODO");
    }

    public BigDecimal getPrice() {
        throw new UnsupportedOperationException("TODO");
    }

    public int getStock() {
        throw new UnsupportedOperationException("TODO");
    }

    public double getRating() {
        throw new UnsupportedOperationException("TODO");
    }

    public String getDescription() {
        throw new UnsupportedOperationException("TODO");
    }

    /** stock &gt; 0 */
    public boolean isInStock() {
        throw new UnsupportedOperationException("TODO");
    }

    // TODO: equals and hashCode based on id ONLY. toString with at least id, name and price.
}
