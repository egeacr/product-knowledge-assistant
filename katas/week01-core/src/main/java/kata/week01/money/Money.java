package kata.week01.money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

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
    private final BigDecimal amount;
    private final String currency;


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
        Objects.requireNonNull(amount);
        Objects.requireNonNull(currency);
        if(amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount must not be negative");
        }
        if (!currency.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Currency must be 3 uppercase letters");
        }
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.currency = currency;
    }

    /** Convenience factory: {@code Money.of("10.50", "TRY")}. */
    public static Money of(String amount, String currency) {
       return new Money(new BigDecimal(amount), currency);
    }

    /** {@code 0.00} in the given currency. */
    public static Money zero(String currency) {
        return new Money(new BigDecimal(0), currency);
    }

    public BigDecimal amount() {
        return amount;
    }

    public String currency() {
        return currency;
    }

    /**
     * Returns a NEW Money with the sum. {@code this} must not change.
     * Different currencies → {@link CurrencyMismatchException} (expected = this currency, actual = other currency).
     */
    public Money add(Money other) {
        if(!this.currency.equals(other.currency)){
            throw new CurrencyMismatchException(this.currency, other.currency);
        }
        BigDecimal sum = this.amount.add(other.amount);
        return new Money(sum, this.currency );
    }

    /** Returns a NEW Money: amount × quantity. Negative quantity → {@link IllegalArgumentException}. */
    public Money multiply(int quantity) {
        if(quantity<0){
            throw new IllegalArgumentException();
        }
        BigDecimal newQuantity = new BigDecimal(quantity);
        BigDecimal newAmount = this.amount.multiply(newQuantity);
        return new Money(newAmount, this.currency);
    }

    /** Different currencies → {@link CurrencyMismatchException}. */
    public boolean isGreaterThan(Money other) {
        return compareTo(other) > 0 ;
    }

    /**
     * Natural ordering by amount. Only money of the same currency can be compared:
     * different currencies → {@link CurrencyMismatchException}.
     */
    @Override
    public int compareTo(Money other) {
        if(!this.currency.equals(other.currency)){
            throw new CurrencyMismatchException(this.currency, other.currency);
        }
        return this.amount.compareTo(other.amount);
    }

    // TODO: override equals, hashCode and toString.
    //  - equals/hashCode: amount + currency (they must use the SAME fields).
    //  - toString format: "10.50 TRY"
    @Override
    public boolean equals(Object o) {
        if(this == o) return true;
        if(!(o instanceof Money other)) return false;
        return amount.equals(other.amount) && currency.equals(other.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount, currency);
    }

    @Override
    public String toString() {
        return amount.toPlainString() + " " + currency;
    }

}
