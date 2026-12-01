# Generic Record Store

A Java Maven project demonstrating a type-safe generic in-memory store for two fintech record types: bank accounts and transactions.

## Features

- Reads UTF-8, semicolon-delimited account and transaction files from `src/main/resources/data`.
- Uses one generic `Storage<T extends Keyed>` implementation for both models.
- Stores records in a `HashMap` for key-based lookup (average O(1)).
- Rejects duplicate keys and keeps the first record encountered.
- Returns defensive, unmodifiable lists from `getAll()` and `sort(...)`.
- Supports `for-each` iteration over a store.
- Sorts accounts by balance and transactions by amount without changing either model.
- Uses `BigDecimal` for monetary values and `LocalDate` for transaction dates.

## Project layout

```text
src/main/java/
  Main.java
  io/       # input file readers
  model/    # Account, Transaction, and Keyed
  storage/  # generic Storage<T>
src/main/resources/data/
  v4_accounts.txt
  v4_transactions.txt
```

## Run

Requirements: JDK 27 and Maven.

```bash
mvn clean package
java -cp target/classes Main
```

The program prints input-row and stored-record counts, performs successful and unsuccessful key lookups, demonstrates duplicate rejection, and prints both sorted collections.

## Duplicate-key policy

The first record for a key is retained. Later rows with the same key are ignored by `Storage.add(...)`, which returns `false`. With the supplied variant 4 files, each file has 40 data rows and 37 unique keys, so each store should contain 37 records.
