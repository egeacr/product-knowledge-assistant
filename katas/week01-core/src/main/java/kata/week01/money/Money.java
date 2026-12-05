package kata.week01.money;

import java.math.BigDecimal;

/**
 * Part 1 — An immutable value object for money.
 *
 * <p>Value object = two instances are equal when all their values are equal
 * ({@code 10.00 TRY} equals {@code 10 TRY}). Compare this with an entity, which is equal by id.
 *
 * <p>Immutability rules to follow:
 * <ol>
 *   <li>The class is {@code final} (already done).</li>
 *   <li>All fields are {@code private final}.</li>
 *   <li>No setters. Methods that "change" money return a NEW instance.</li>
 *   <li>Validate in the constructor, so an invalid Money can never exist.</li>
 * </ol>
 *
 * <p>Tests: {@code MoneyTest}.
 */
public final class Money implements Comparable<Money> {

    // TODO: add the fields (amount, currency).

    /**
     * Rules:
     * <ul>
     *   <li>{@code amount} and {@code currency} must not be null → {@link NullPointerException}
     *       (hint: {@code Objects.requireNonNull}).</li>
     *   <li>{@code amount} must not be negative → {@link IllegalArgumentException}.</li>
     *   <li>{@code currency} must be exactly 3 uppercase letters, e.g. "TRY", "EUR" → otherwise {@link IllegalArgumentException}.</li>
     *   <li>{@code amount} is always stored with 2 decimals: {@code setScale(2, RoundingMode.HALF_UP)}.</li>
     * </ul>
     */
    public Money(BigDecimal amount, String currency) {
        throw new UnsupportedOperationException("TODO: Money constructor");
    }

    /** Convenience factory: {@code Money.of("10.50", "TRY")}. */
    public static Money of(String amount, String currency) {
        throw new UnsupportedOperationException("TODO: of");
    }

    /** {@code 0.00} in the given currency. */
    public static Money zero(String currency) {
        throw new UnsupportedOperationException("TODO: zero");
    }

    public BigDecimal amount() {
        throw new UnsupportedOperationException("TODO: amount");
    }

    public String currency() {
        throw new UnsupportedOperationException("TODO: currency");
    }

    /**
     * Returns a NEW Money with the sum. {@code this} must not change.
     * Different currencies → {@link CurrencyMismatchException} (expected = this currency, actual = other currency).
     */
    public Money add(Money other) {
        throw new UnsupportedOperationException("TODO: add");
    }

    /** Returns a NEW Money: amount × quantity. Negative quantity → {@link IllegalArgumentException}. */
    public Money multiply(int quantity) {
        throw new UnsupportedOperationException("TODO: multiply");
    }

    /** Different currencies → {@link CurrencyMismatchException}. */
    public boolean isGreaterThan(Money other) {
        throw new UnsupportedOperationException("TODO: isGreaterThan");
    }

    /**
     * Natural ordering by amount. Only money of the same currency can be compared:
     * different currencies → {@link CurrencyMismatchException}.
     */
    @Override
    public int compareTo(Money other) {
        throw new UnsupportedOperationException("TODO: compareTo");
    }

    // TODO: override equals, hashCode and toString.
    //  - equals/hashCode: amount + currency (they must use the SAME fields).
    //  - toString format: "10.50 TRY"
}
