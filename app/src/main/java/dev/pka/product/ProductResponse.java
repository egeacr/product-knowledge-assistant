package dev.pka.product;

import java.math.BigDecimal;

public record ProductResponse (
        String id,
        String name,
        Category category,
        BigDecimal price,
        boolean inStock,
        double rating
) {




    static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                product.isInStock(),
                product.getRating()
        );
    }



}
