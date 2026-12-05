package dev.pka.product;

/** Unchecked. In week 3 a @ControllerAdvice will turn this into HTTP 404. */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String id) {
        super("Product not found: " + id);
    }
}
