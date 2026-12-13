package dev.pka.product;

import java.math.BigDecimal;
import java.util.Objects;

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
    private final String id;
    private final String name;
    private final Category category;
    private final BigDecimal price;
    private final int stock;
    private final double rating;
    private final String description;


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

        if(id == null || id.isBlank()){
            throw new IllegalArgumentException("Product id must not be blank");
        }

        if(name == null || name.isBlank()){
            throw new IllegalArgumentException("Product name must not be blank");
        }

        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(price, "price");
        Objects.requireNonNull(description, "description");
        if(price.compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalArgumentException("Price must not be negative");
        }
        if(stock < 0 ) {
            throw new IllegalArgumentException("Stock must not be negative");
        }

        if (rating < 0.0 || rating > 5.0) {
            throw new IllegalArgumentException("Rating must be between 0 and 5");
        }

        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.rating = rating;
        this.description = description;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public BigDecimal getPrice() { return price; }
    public int getStock() { return stock; }
    public double getRating() { return rating; }
    public String getDescription() { return description; }

    /** stock &gt; 0 */
    public boolean isInStock() {
        return stock > 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Product{id=" + id + ", name=" + name + ", price=" + price + "}";
    }}
