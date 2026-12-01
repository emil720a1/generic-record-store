package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Transaction implements Keyed {
    private final String id;
    private final String iban;
    private final BigDecimal amount;
    private final LocalDate date;

    public Transaction(
            String id,
            String iban,
            BigDecimal amount,
            LocalDate date
    ) {
        this.id = id;
        this.iban = iban;
        this.amount = amount;
        this.date = date;
    }

    public String getId() {
        return id;
    }

    public String getIban() {
        return iban;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    @Override
    public String getKey() {
        return id;
    }

    @Override
    public String toString() {
        return "Transaction{id='" + id + "', iban='" + iban
                + "', amount=" + amount + ", date=" + date + '}';
    }
}
