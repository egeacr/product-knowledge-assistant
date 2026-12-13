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
        if(value != null) {
            for(Category category: values()){
                if(category.name().equalsIgnoreCase(value.trim())){
                    return category;
                }
            }
        }
        throw new IllegalArgumentException("Unknown category: " + value);
    }
}
