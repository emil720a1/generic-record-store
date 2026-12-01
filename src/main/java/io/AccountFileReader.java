package io;

import model.Account;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;


public class AccountFileReader {
    public List<Account> read(InputStream input) throws IOException {
        List<Account> accounts = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {

            String header = reader.readLine();
            if (header == null) {
                throw new IOException("Файл рахунків порожній: відсутній заголовок");
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                String[] fields = line.split(";", -1);
                if (fields.length != 3) {
                    throw new IOException("Некоректний рядок рахунків " + lineNumber
                            + ": очікується 3 поля, отримано " + fields.length);
                }

                try {
                    accounts.add(new Account(
                            fields[0].trim(),
                            fields[1].trim(),
                            new BigDecimal(fields[2].trim())
                    ));
                } catch (RuntimeException exception) {
                    throw new IOException("Некоректні дані рахунку у рядку " + lineNumber
                            + ": " + line, exception);
                }
            }
        }
        return accounts;
    }
}
