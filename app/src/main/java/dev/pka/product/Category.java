package dev.pka.product;

/** Product categories. */
public enum Category {
    ELECTRONICS,
    ACCESSORIES,
    SPORTS,
    HOME;

    /**
     * TODO (T1.2): Parses a category name.
     * <ul>
     *   <li>Case-insensitive and ignores surrounding spaces: "sports", " Home " → SPORTS, HOME.</li>
     *   <li>Unknown value or null → {@link IllegalArgumentException} with message "Unknown category: BOOKS".</li>
     * </ul>
     * Hint: {@code values()} gives all constants. Why not just call {@code valueOf}? Try it with "sports".
     */
    public static Category fromString(String value) {
        throw new UnsupportedOperationException("TODO: T1.2 Category.fromString");
    }
}
