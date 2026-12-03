package lab7;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Lab7Transaction(
        String id,
        String category,
        BigDecimal amount,
        LocalDate date
) {
    @Override
    public String toString() {
        return id + " | " + category + " | " + amount.toPlainString() + " | " + date;
    }
}
