package model;

import java.math.BigDecimal;

public class Account implements Keyed {
    private final String iban;
    private final String owner;
    private final BigDecimal balance;

    public Account(String iban, String owner, BigDecimal balance) {
        this.iban = iban;
        this.owner = owner;
        this.balance = balance;
    }

    public String getIban() {
        return iban;
    }

    public String getOwner(){
        return owner;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    @Override
    public String getKey() {
        return iban;
    }

    @Override
    public String toString() {
        return "Account{iban='" + iban + "', owner='" + owner
                + "', balance=" + balance + '}';
    }
}
