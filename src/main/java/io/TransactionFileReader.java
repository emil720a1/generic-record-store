package io;

import model.Transaction;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransactionFileReader {
    public List<Transaction> read(InputStream input) throws IOException {
        List<Transaction> transactions = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String header = reader.readLine(); // пропускаємо заголовок
            if (header == null) {
                throw new IOException("Файл транзакцій порожній: відсутній заголовок");
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                String[] fields = line.split(";", -1);
                if (fields.length != 4) {
                    throw new IOException("Некоректний рядок транзакцій " + lineNumber
                            + ": очікується 4 поля, отримано " + fields.length);
                }

                try {
                    transactions.add(new Transaction(
                            fields[0].trim(),
                            fields[1].trim(),
                            new BigDecimal(fields[2].trim()),
                            LocalDate.parse(fields[3].trim())
                    ));
                } catch (RuntimeException exception) {
                    throw new IOException("Некоректні дані транзакції у рядку " + lineNumber
                            + ": " + line, exception);
                }
            }
        }
        return transactions;
    }
}
