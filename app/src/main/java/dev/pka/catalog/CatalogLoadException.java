package dev.pka.catalog;

/**
 * Thrown when the product catalog cannot be loaded.
 *
 * <p>Unchecked, and always keeps the original exception as the {@code cause}, so the stack trace
 * still shows what really went wrong (e.g. a NumberFormatException on line 5).
 */
public class CatalogLoadException extends RuntimeException {

    public CatalogLoadException(String message) {
        super(message);
    }

    public CatalogLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
