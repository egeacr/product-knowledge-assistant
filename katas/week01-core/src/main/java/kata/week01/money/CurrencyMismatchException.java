package kata.week01.money;

/**
 * Thrown when two Money values with different currencies are combined.
 *
 * <p>Why does it extend {@link RuntimeException} (unchecked) instead of {@link Exception} (checked)?
 * Mixing currencies is a programming error, not something the caller can reasonably recover from.
 */
public class CurrencyMismatchException extends RuntimeException {

    public CurrencyMismatchException(String expected, String actual) {
        // TODO: build a meaningful message. The test expects exactly:
        //  "Currency mismatch: expected TRY but was EUR"
        super("TODO");
    }
}
