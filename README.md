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

## Laboratory 7: transaction analytics with Stream API

The variant 4 command-line report reads a semicolon-delimited UTF-8 file and a transaction ID to search for. It removes exact duplicate records, prints transaction counts and total amounts by alphabetically sorted category, lists the five highest amounts (ties are ordered by transaction ID), and reports either the matching transaction or `не знайдено`.

Run it from the project root after compiling with Maven:

```bash
mvn package
java -cp target/classes Main src/main/resources/data/v4_transactions_lab7.txt TX-650025
java -cp target/classes Main src/main/resources/data/v4_transactions_lab7.txt TX-000000
```

The two sample commands demonstrate a key present in the dataset and a missing key. The original Generic Record Store demo still runs when `Main` is started without arguments.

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

## Practical 7: functional style

The same project also demonstrates Java functional programming concepts for variant 4 (transactions):

- Sorts ten transactions by amount with an anonymous `Comparator`, a lambda, and `Comparator.comparing` with a method reference.
- Compares a `for-each` accumulation with a Stream API reduction for transaction amounts greater than 5,000.
- Shows that `peek` runs only when a terminal stream operation is invoked.
- Demonstrates `Optional.empty()`, the `NoSuchElementException` from `get()`, and safe extraction with `map(...).orElse(...)`.
- Documents the compiler error that occurs when a lambda attempts to mutate a captured local counter (`calls`). The intentionally invalid example is kept as a comment so the project remains compilable.

Run with JDK 27 and Maven:

```bash
mvn clean package
java -cp target/classes Main
```

## Duplicate-key policy

The first record for a key is retained. Later rows with the same key are ignored by `Storage.add(...)`, which returns `false`. With the supplied variant 4 files, each file has 40 data rows and 37 unique keys, so each store should contain 37 records.
