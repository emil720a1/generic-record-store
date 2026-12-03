import io.AccountFileReader;
import io.TransactionFileReader;
import lab7.Lab7TransactionReport;
import model.Account;
import model.Transaction;
import storage.Storage;

import java.io.IOException;
import java.io.InputStream;
import java.util.Comparator;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length > 0) {
            if (args.length != 2) {
                throw new IllegalArgumentException(
                        "Використання: Main <шлях-до-файлу> <id-для-пошуку>");
            }
            Lab7TransactionReport.run(args[0], args[1]);
            return;
        }

        AccountFileReader accountReader = new AccountFileReader();
        TransactionFileReader transactionFileReader = new TransactionFileReader();

        List<Account> accountRows;

        try (InputStream input =
                Main.class.getResourceAsStream("/data/v4_accounts.txt")) {
            if (input == null) {
                throw new IllegalStateException("Не знайдено файл рахунків");
            }
            accountRows = accountReader.read(input);
        }
        List<Transaction> transactionRows;
        try (InputStream input =
                     Main.class.getResourceAsStream("/data/v4_transactions.txt")) {
            if (input == null) {
                throw new IllegalStateException("Не знайдено файл транзакцій");
            }
            transactionRows = transactionFileReader.read(input);
        }

        Storage<Account> accountStorage = new Storage<>();
        Storage<Transaction> transactionStorage = new Storage<>();

        int addedAccounts = 0;
        for (Account account : accountRows) {
            if (accountStorage.add(account)) {
                addedAccounts++;
            }
        }

        int addedTransactions = 0;
        for (Transaction transaction : transactionRows) {
            if (transactionStorage.add(transaction)) {
                addedTransactions++;
            }
        }

        System.out.println("Accounts: рядків " + accountRows.size()
                + ", у сховищі " + accountStorage.getAll().size());
        System.out.println("Transactions: рядків " + transactionRows.size()
                + ", у сховищі " + transactionStorage.getAll().size());

        System.out.println("Успішно додано рахунків: " + addedAccounts);
        System.out.println("Успішно додано транзакцій: " + addedTransactions);

        System.out.println("Пошук рахунку: "
                + accountStorage.getByKey(
                "UA343052996198833502951830202"));

        System.out.println("Пошук транзакції: "
                + transactionStorage.getByKey("TX-677704"));

        System.out.println("Відсутній рахунок: "
                + accountStorage.getByKey("NO-SUCH-IBAN"));

        System.out.println("Відсутня транзакція: "
                + transactionStorage.getByKey("TX-000000"));

        System.out.println("\nДодавання повторного ключа (очікується false): "
                + accountStorage.add(accountRows.get(0)));

        System.out.println("\nРахунки за балансом:");
        for (Account account : accountStorage.sort(
                Comparator.comparing(Account::getBalance))) {
            System.out.println(account.getIban() + " | " + account.getOwner()
                    + " | " + account.getBalance());
        }

        System.out.println("\nТранзакції за сумою:");
        for (Transaction transaction : transactionStorage.sort(
                Comparator.comparing(Transaction::getAmount))) {
            System.out.println(transaction.getId() + " | " + transaction.getIban()
                    + " | " + transaction.getAmount() + " | " + transaction.getDate());
        }

        System.out.println("\nПеревірка обходу сховища через for-each:");
        int iteratedAccounts = 0;
        for (Account ignored : accountStorage) {
            iteratedAccounts++;
        }
        System.out.println("Перебрано рахунків: " + iteratedAccounts);

        FunctionalStyleDemo.run();
    }
}
