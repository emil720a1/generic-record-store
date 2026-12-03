import model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** Demonstrates lambdas, method references, streams, and Optional for Practical 7. */
public final class FunctionalStyleDemo {
    private static final BigDecimal FILTER_THRESHOLD = new BigDecimal("5000");
    private static final BigDecimal MISSING_TRANSACTION_THRESHOLD =
            new BigDecimal("10000000");

    private FunctionalStyleDemo() {
    }

    public static void run() {
        List<Transaction> transactions = createTransactions();

        System.out.println("\n========== Практична робота №7: функціональний стиль ==========");
        System.out.println("Початковий список транзакцій (" + transactions.size() + "): ");
        printTransactions(transactions);

        demonstrateSorting(transactions);
        demonstrateEffectivelyFinalRule(transactions);
        demonstrateLoopAndStream(transactions);
        demonstratePeekLaziness(transactions);
        demonstrateOptional(transactions);
    }

    private static List<Transaction> createTransactions() {
        return new ArrayList<>(List.of(
                transaction("TX-701", "1200.00"),
                transaction("TX-702", "5400.50"),
                transaction("TX-703", "7000.00"),
                transaction("TX-704", "4100.00"),
                transaction("TX-705", "12500.00"),
                transaction("TX-706", "2500.00"),
                transaction("TX-707", "9999.99"),
                transaction("TX-708", "5000.00"),
                transaction("TX-709", "310.25"),
                transaction("TX-710", "6500.00")
        ));
    }

    private static Transaction transaction(String id, String amount) {
        return new Transaction(
                id,
                "TEST-IBAN",
                new BigDecimal(amount),
                LocalDate.of(2026, 11, 1)
        );
    }

    private static void demonstrateSorting(List<Transaction> transactions) {
        System.out.println("\n--- 1. Сортування за сумою: анонімний Comparator ---");
        List<Transaction> anonymousSorted = new ArrayList<>(transactions);
        anonymousSorted.sort(new Comparator<>() {
            @Override
            public int compare(Transaction first, Transaction second) {
                return first.getAmount().compareTo(second.getAmount());
            }
        });
        printTransactions(anonymousSorted);

        System.out.println("\n--- Сортування за сумою: lambda ---");
        List<Transaction> lambdaSorted = new ArrayList<>(transactions);
        lambdaSorted.sort((first, second) ->
                first.getAmount().compareTo(second.getAmount()));
        printTransactions(lambdaSorted);

        System.out.println("\n--- Сортування за сумою: Comparator.comparing + method reference ---");
        List<Transaction> methodReferenceSorted = transactions.stream()
                .sorted(Comparator.comparing(Transaction::getAmount))
                .toList();
        printTransactions(methodReferenceSorted);

        boolean sameOrder = anonymousSorted.equals(lambdaSorted)
                && lambdaSorted.equals(methodReferenceSorted);
        System.out.println("Усі три способи дають однаковий порядок: " + sameOrder);
        System.out.println("Кількість елементів у кожному результаті: "
                + anonymousSorted.size() + ", " + lambdaSorted.size() + ", "
                + methodReferenceSorted.size());
    }

    private static void demonstrateEffectivelyFinalRule(List<Transaction> transactions) {
        System.out.println("\n--- Лічильник усередині lambda-компаратора ---");
        System.out.println("Код calls++; усередині lambda не компілюється:");
        System.out.println("local variables referenced from a lambda expression "
                + "must be final or effectively final");
        System.out.println("Причина: збільшення calls змінює локальну змінну, "
                + "захоплену лямбдою.");

        // This intentionally invalid example is documented, not compiled:
        // int calls = 0;
        // Comparator<Transaction> counting = (a, b) -> {
        //     calls++;
        //     return a.getAmount().compareTo(b.getAmount());
        // };
        // transactions.sort(counting);
    }

    private static void demonstrateLoopAndStream(List<Transaction> transactions) {
        System.out.println("\n--- 2. Сума транзакцій понад 5000 ---");
        BigDecimal loopSum = sumWithLoop(transactions);
        BigDecimal streamSum = transactions.stream()
                .filter(transaction -> transaction.getAmount()
                        .compareTo(FILTER_THRESHOLD) > 0)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        System.out.println("Цикл for-each: " + loopSum);
        System.out.println("Stream API:    " + streamSum);
        System.out.println("Результати збігаються: " + loopSum.equals(streamSum));
    }

    private static BigDecimal sumWithLoop(List<Transaction> transactions) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Transaction transaction : transactions) {
            if (transaction.getAmount().compareTo(FILTER_THRESHOLD) > 0) {
                sum = sum.add(transaction.getAmount());
            }
        }
        return sum;
    }

    private static void demonstratePeekLaziness(List<Transaction> transactions) {
        System.out.println("\n--- peek з термінальною операцією ---");
        long matchedCount = transactions.stream()
                .filter(transaction -> transaction.getAmount()
                        .compareTo(FILTER_THRESHOLD) > 0)
                .peek(transaction -> System.out.println("peek: " + transaction.getId()))
                .count();
        System.out.println("Кількість оброблених транзакцій: " + matchedCount);

        System.out.println("\n--- peek без термінальної операції ---");
        Stream<Transaction> lazyPipeline = transactions.stream()
                .filter(transaction -> transaction.getAmount()
                        .compareTo(FILTER_THRESHOLD) > 0)
                .peek(transaction -> System.out.println("Цей рядок не з'явиться: "
                        + transaction.getId()));
        System.out.println("Конвеєр створено, але peek ще не виконувався.");
        // Closing without a terminal operation still does not traverse the stream.
        lazyPipeline.close();
    }

    private static void demonstrateOptional(List<Transaction> transactions) {
        System.out.println("\n--- 3. Optional: пошук без результату ---");
        Optional<Transaction> missing = transactions.stream()
                .filter(transaction -> transaction.getAmount()
                        .compareTo(MISSING_TRANSACTION_THRESHOLD) > 0)
                .findFirst();
        System.out.println("Результат пошуку: " + missing);

        try {
            missing.get();
        } catch (java.util.NoSuchElementException exception) {
            System.out.println("Виклик get() спричинив: "
                    + exception.getClass().getName() + ": " + exception.getMessage());
        }
        System.out.println("Безпечний результат через map/orElse: "
                + missing.map(Transaction::getId).orElse("не знайдено"));

        System.out.println("\n--- Optional: пошук за умовою фільтрації (> 5000) ---");
        Optional<Transaction> found = transactions.stream()
                .filter(transaction -> transaction.getAmount()
                        .compareTo(FILTER_THRESHOLD) > 0)
                .findFirst();
        System.out.println("Результат пошуку: " + found);
        System.out.println("Назва/ID через map/orElse: "
                + found.map(Transaction::getId).orElse("не знайдено"));
    }

    private static void printTransactions(List<Transaction> transactions) {
        transactions.forEach(transaction -> System.out.println(
                transaction.getId() + " | " + transaction.getAmount()));
    }
}
