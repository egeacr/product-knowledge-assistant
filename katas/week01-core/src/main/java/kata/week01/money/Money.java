package kata.week01.money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;


public final class Money implements Comparable<Money> {


    private final BigDecimal amount;
    private final String currency;


    public Money(BigDecimal amount, String currency) {
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(currency, "currency");
        if(amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount must not be negative");
        }
        if (!currency.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Currency must be 3 uppercase letters");
        }
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.currency = currency;
    }

    public static Money of(String amount, String currency) {
       return new Money(new BigDecimal(amount), currency);
    }


    public static Money zero(String currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    public BigDecimal amount() {
        return amount;
    }

    public String currency() {
        return currency;
    }

   private void requireSameCurrency(Money other){
       if(!this.currency.equals(other.currency)){
           throw new CurrencyMismatchException(this.currency, other.currency);
       }
   }

    public Money add(Money other) {
        requireSameCurrency(other);
        BigDecimal sum = this.amount.add(other.amount);
        return new Money(sum, this.currency );
    }

    public Money multiply(int quantity) {
        if(quantity<0){
            throw new IllegalArgumentException("Quantity must not be negative");
        }
        BigDecimal newQuantity = BigDecimal.valueOf(quantity);
        BigDecimal newAmount = this.amount.multiply(newQuantity);
        return new Money(newAmount, this.currency);
    }

    public boolean isGreaterThan(Money other) {
        return compareTo(other) > 0 ;
    }


    @Override
    public int compareTo(Money other) {
        requireSameCurrency(other);
        return this.amount.compareTo(other.amount);
    }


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
