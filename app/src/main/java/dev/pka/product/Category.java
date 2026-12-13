package dev.pka.product;

/** Product categories. */
public enum Category {
    ELECTRONICS,
    ACCESSORIES,
    SPORTS,
    HOME;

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
