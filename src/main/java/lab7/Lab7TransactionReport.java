package lab7;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class Lab7TransactionReport {
    private Lab7TransactionReport() {
    }

    public static void run(String filePath, String searchId) throws IOException {
        List<String> lines = Files.readAllLines(Path.of(filePath), StandardCharsets.UTF_8);
        if (lines.isEmpty()) {
            throw new IOException("Файл порожній або не містить заголовка: " + filePath);
        }

        List<Lab7Transaction> transactions = lines.stream()
                .skip(1)
                .filter(line -> !line.isBlank())
                .map(Lab7TransactionReport::parse)
                .distinct()
                .toList();

        System.out.println("Файл: " + filePath);
        System.out.println("Рядків даних у файлі: " + lines.stream().skip(1)
                .filter(line -> !line.isBlank()).count());
        System.out.println("Унікальних транзакцій: " + transactions.size());

        Map<String, CategorySummary> byCategory = transactions.stream()
                .collect(Collectors.groupingBy(
                        Lab7Transaction::category,
                        TreeMap::new,
                        Collectors.collectingAndThen(Collectors.toList(), items ->
                                new CategorySummary(
                                        items.size(),
                                        items.stream()
                                                .map(Lab7Transaction::amount)
                                                .reduce(BigDecimal.ZERO, BigDecimal::add)
                                )
                        )
                ));

        System.out.println("\nПідсумки за категоріями (за абеткою):");
        byCategory.forEach((category, summary) -> System.out.println(
                category + ": записів " + summary.count()
                        + ", сума " + summary.total().toPlainString()));

        Comparator<Lab7Transaction> highestAmountFirst =
                Comparator.comparing(Lab7Transaction::amount).reversed()
                        .thenComparing(Lab7Transaction::id);
        List<Lab7Transaction> topFive = transactions.stream()
                .sorted(highestAmountFirst)
                .limit(5)
                .toList();

        System.out.println("\nТоп-5 транзакцій за сумою:");
        topFive.forEach(System.out::println);

        Optional<Lab7Transaction> found = transactions.stream()
                .filter(transaction -> transaction.id().equals(searchId))
                .findFirst();
        System.out.println("\nПошук " + searchId + ": "
                + found.map(Lab7Transaction::toString).orElse("не знайдено"));
    }

    private static Lab7Transaction parse(String line) {
        String[] fields = line.split(";", -1);
        if (fields.length != 4) {
            throw new IllegalArgumentException("Очікується 4 поля у рядку: " + line);
        }
        try {
            return new Lab7Transaction(
                    fields[0].trim(),
                    fields[1].trim(),
                    new BigDecimal(fields[2].trim()),
                    LocalDate.parse(fields[3].trim())
            );
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Некоректний рядок транзакції: " + line, exception);
        }
    }

    private record CategorySummary(int count, BigDecimal total) {
    }
}
