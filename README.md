# LedgerX | Java Banking Transaction System

**A transaction-safe, database-backed banking simulator built with Core Java, JDBC and MySQL.**

![Java 17+](https://img.shields.io/badge/Java-17%2B-ED8B00?style=flat-square) ![MySQL](https://img.shields.io/badge/MySQL-8.0.16%2B-4479A1?style=flat-square) ![JDBC](https://img.shields.io/badge/JDBC-Database%20Connectivity-2563EB?style=flat-square) ![CLI](https://img.shields.io/badge/Interface-CLI-343A40?style=flat-square) ![ACID](https://img.shields.io/badge/Transactions-ACID-198754?style=flat-square) ![Offline checks](https://img.shields.io/badge/Offline%20checks-16%20passed-198754?style=flat-square)

LedgerX is a local educational banking application that simulates customer registration, authentication, deposits, withdrawals, account-to-account transfers, balance inquiries and transaction statements. It uses a relational database to retain information across sessions and JDBC transactions to protect the consistency of account balances.

Unlike a simple banking program that stores balances in Java variables, LedgerX separates the terminal interface, business rules, persistence and security into dedicated modules. It demonstrates the foundations of enterprise Java development without requiring Spring Boot or a web framework.

> **Educational use only:** LedgerX does not connect to real banks, payment gateways or real money. All accounts, balances and transfers are simulated. Run it locally with demo data.

## Contents

- [Features](#features)
- [Live terminal demonstration](#live-terminal-demonstration)
- [Technology stack](#technology-stack)
- [System architecture](#system-architecture)
- [How the project is built](#how-the-project-is-built)
- [Database design](#database-design)
- [JDBC and transaction management](#jdbc-and-transaction-management)
- [Complete CLI walkthrough](#complete-cli-walkthrough)
- [Transaction logic and algorithms](#transaction-logic-and-algorithms)
- [Security and validation](#security-and-validation)
- [Windows quick start](#windows-quick-start)
- [Project structure](#project-structure)
- [Testing and troubleshooting](#testing-and-troubleshooting)
- [Skills and interview preparation](#skills-and-interview-preparation)
- [Limitations and future improvements](#limitations-and-future-improvements)

## Features

| Feature | What it does | Engineering concept |
|---|---|---|
| Registration | Creates a customer and one unique simulated bank account | OOP, relational data, uniqueness |
| Login | Verifies the customer's credentials | Password hashing, authentication |
| Deposit | Adds simulated money to an account | SQL update, transaction commit |
| Withdraw | Subtracts money only when sufficient funds are available | Validation, row locking |
| Transfer | Moves money between two accounts | Atomic transaction, concurrency, rollback |
| Balance | Retrieves the current account balance | JDBC query, exact decimal arithmetic |
| History | Displays the latest 20 transactions | SQL retrieval, ordering |
| CSV export | Exports up to 10,000 transaction records | File handling, reporting |
| Transaction references | Generates a UUID for each committed banking operation | Unique operation identification |
| Database safety | Uses prepared statements, foreign keys and check constraints | Data integrity, SQL injection prevention |

## Live terminal demonstration

The following screenshots are from a real local LedgerX session provided by the developer. Personal identifiers and the transaction reference have been obscured for public repository use; the menu, amounts and success messages are unchanged.

### Account registration

![LedgerX registration in Windows Command Prompt](docs/images/account-registration.png)

The screenshot demonstrates launching `run.bat`, selecting registration, entering customer details and receiving a newly created simulated account number. The account number is used to identify the account for transfers.

### Login and successful deposit

![LedgerX login and deposit in Windows Command Prompt](docs/images/login-and-deposit.png)

The screenshot shows a successful login with an initial balance of **INR 0.00**, followed by a deposit of **INR 500.00**. The transaction is committed, a reference is returned and the displayed balance changes to **INR 500.00**.

| Observed action | Before | Change | After |
|---|---:|---:|---:|
| Deposit | INR 0.00 | + INR 500.00 | INR 500.00 |

These screenshots demonstrate registration, login and deposit, not the execution of the other operations. Later examples are illustrative scenarios you can reproduce locally.

## Technology stack

| Technology | Purpose in LedgerX |
|---|---|
| Java 17+ | Core program, models, business rules, validation and CLI |
| OOP | Separates responsibilities into reusable classes |
| JDBC | Connects Java to MySQL and executes SQL statements |
| MySQL / InnoDB transaction concepts | Persistent relational data and transactional updates |
| SQL | Creates tables, inserts records, reads and updates balances |
| `BigDecimal` / exact decimal arithmetic | Avoids floating-point rounding errors in money calculations |
| PBKDF2-HMAC-SHA256 | Salted password hashing and verification |
| UUID | Unique reference for each committed banking operation |
| CSV | Portable transaction statement format |
| Maven (optional) | Dependency management and shaded JAR packaging |
| Windows batch scripts | Build, run and test commands |

No API key, external cloud service, GUI or Python environment is required. A local MySQL server and Connector/J driver are required for database operations.

## System architecture

The application follows a layered design: the CLI gathers input, services enforce banking rules, data access objects (DAOs) perform persistence operations and the database stores records. The diagram is a conceptual overview based on the documented project layout, not an exact call graph.

```mermaid
flowchart TD
    U[Customer using terminal] --> M[Main.java]
    M --> UI[ConsoleUI]
    UI --> A[AuthService]
    UI --> B[BankService]
    A --> P[Passwords]
    A --> C[CustomerDao]
    A --> D[AccountDao]
    B --> D
    B --> T[TransactionDao]
    B --> E[StatementExporter / Money utilities]
    C --> J[Database / JDBC]
    D --> J
    T --> J
    J --> DB[(MySQL: ledgerx)]
    DB --- CU[customers]
    DB --- AC[accounts]
    DB --- TR[transactions]
```

### What each layer does

| Layer | Classes / modules | Responsibility |
|---|---|---|
| Entry point | `Main.java` | Starts the application |
| Presentation | `ConsoleUI.java` | Displays menus, reads input and presents results |
| Business logic | `AuthService`, `BankService` | Coordinates authentication and validates banking operations |
| Data access | `CustomerDao`, `AccountDao`, `TransactionDao` | Encapsulates database reads and writes |
| Configuration | `Database.java` | JDBC connections and transaction wrapper |
| Domain models | `Customer`, `Account`, `Transaction`, `TransactionType` | Represents banking entities and operation types |
| Security | `Passwords.java` | Password hashing and verification |
| Utilities | `Money`, `StatementExporter` | Monetary values and CSV statements |

### Example: from a deposit request to the database

```mermaid
sequenceDiagram
    participant U as Customer
    participant UI as ConsoleUI
    participant S as Banking service
    participant D as DAO / JDBC
    participant DB as MySQL
    U->>UI: Select Deposit; enter 500
    UI->>S: Request deposit
    S->>S: Validate amount and account
    S->>D: Perform transactional update
    D->>DB: Read/lock balance, update, record operation
    DB-->>D: Commit successful
    D-->>S: Operation result
    S-->>UI: Reference and updated balance
    UI-->>U: Available INR 500.00
```

## How the project is built

The following development sequence explains how the documented modules fit together. It is a guide to understanding the implementation, not a claim about the chronological order in which the original source was written.

| Stage | Implementation | Why it matters |
|---|---|---|
| 1. Define the problem | Simulate basic banking operations and local user accounts | Establishes the scope |
| 2. Design the database | Create customer, account and transaction tables | Keeps data persistent and relational |
| 3. Build models | Represent customers, accounts and transactions as Java objects | Makes the domain easier to reason about |
| 4. Configure JDBC | Create database connection and transaction utilities | Bridges Java and MySQL |
| 5. Build DAOs | Move SQL operations into dedicated classes | Separates persistence from business rules |
| 6. Implement security | Hash passwords, verify login, use prepared statements | Protects credentials and input handling |
| 7. Implement services | Add deposit, withdrawal, transfer, history and balance rules | Keeps core logic independent of terminal formatting |
| 8. Build CLI | Add registration, login and banking menus | Makes the project usable without a GUI |
| 9. Add CSV and tests | Export history, check validation and transaction behavior | Improves usability and correctness |
| 10. Package and document | Build scripts, optional Maven packaging, setup guide | Makes the project reproducible |

### Object-oriented programming in LedgerX

- **Encapsulation:** keep database access and banking rules inside their respective classes instead of exposing raw SQL to the CLI.
- **Abstraction:** the caller requests a banking operation without managing each SQL statement itself.
- **Separation of concerns:** `ConsoleUI` presents data, service classes coordinate rules and DAOs handle persistence.
- **Composition:** the application combines domain models, service objects, DAOs and utilities to complete workflows.

Inheritance and polymorphism are not claimed as major implementation features without inspecting the corresponding source code. Good OOP is about appropriate design, not forcing all four principles into every class.

## Database design

### Why use MySQL?

A Java variable only holds data while the program is running. MySQL stores account details, password hashes, balances and transaction history persistently, allowing customers to log out, close the application and log back in later without losing their records.

The database is named `ledgerx`. Its schema is defined in [`database/schema.sql`](database/schema.sql), which creates three tables without deleting existing records. The original README describes foreign keys, check constraints and row locking.

### Entity relationship model

```mermaid
erDiagram
    CUSTOMERS ||--|| ACCOUNTS : owns
    ACCOUNTS ||--o{ TRANSACTIONS : participates_in
```

This is a simplified conceptual ER diagram: every registered customer has one simulated account, and an account can participate in many transactions. A transfer involves both a sending and receiving account. Exact field names, foreign-key directions, types and the physical representation of transfer records must be read from `database/schema.sql`; they are not inferred here.

### Table responsibilities

| Table | Information represented | Why it exists |
|---|---|---|
| `customers` | Customer identity, email and salted password hash | Registration and authentication |
| `accounts` | Customer association, unique account identity and balance | Current financial state of each simulated account |
| `transactions` | Banking activity, amount and operation reference | Transaction history and CSV reporting |

#### Example database state (illustrative, not an exact schema dump)

**Customers**

| Customer identity | Name | Email | Password representation |
|---|---|---|---|
| C1 | Demo Customer A | alice@example.test | Salted hash |
| C2 | Demo Customer B | bob@example.test | Salted hash |

**Accounts**

| Account alias | Customer | Balance (INR) |
|---|---|---:|
| A | C1 | 5,000.00 |
| B | C2 | 1,000.00 |

**Transaction information**

| Reference alias | Operation | Account(s) | Amount (INR) |
|---|---|---|---:|
| R1 | Deposit | A | 5,000.00 |
| R2 | Deposit | B | 1,000.00 |
| R3 | Transfer | A → B | 500.00 |

After R3, account A becomes INR 4,500.00 and B becomes INR 1,500.00. The aliases are explanatory labels rather than the application's real IDs or actual SQL column names. The operation table is a logical view, not a claim about how many database rows a transfer creates.

### SQL concepts used

| Concept | Meaning | Banking use |
|---|---|---|
| Primary key | Identifies a row uniquely | Distinguish database records |
| Unique constraint | Prevents duplicate values | Unique account identification |
| Foreign key | Links records across tables | Maintain valid relationships |
| Check constraint | Rejects values that break database rules | Enforce applicable value restrictions |
| SELECT | Reads records | Login, balance and history |
| INSERT | Creates records | Registration and transaction recording |
| UPDATE | Changes an existing record | Adjust account balance |
| Transaction | Groups database changes | Keep transfer operations atomic |
| Row lock | Coordinates conflicting updates | Prevent simultaneous operations from using stale balances |

To inspect the **actual** local schema in MySQL Workbench after installing it:

```sql
USE ledgerx;
SHOW TABLES;
DESCRIBE customers;
DESCRIBE accounts;
DESCRIBE transactions;
SHOW CREATE TABLE accounts;
SHOW CREATE TABLE transactions;
```

To inspect only the known balance column without exposing password hashes:

```sql
SELECT balance FROM ledgerx.accounts;
SELECT COUNT(*) AS transaction_records FROM ledgerx.transactions;
```

These commands are read-only; they do not create, update or delete records. Avoid posting real database output containing personal information or credential hashes.

## JDBC and transaction management

**JDBC (Java Database Connectivity)** is the standard Java API for communicating with relational databases. MySQL Connector/J is the driver that implements JDBC for MySQL.

```text
Java program --> JDBC API --> MySQL Connector/J --> MySQL server
                    ^                               |
                    +----------- Results -----------+
```

A typical JDBC workflow opens a connection, creates a prepared statement, binds parameters, executes the statement, reads results when applicable and closes resources. Transactions group multiple statements on the same connection.

### Prepared statements

The original project documents the use of prepared SQL statements. A simplified example using the documented `accounts.balance` column is:

```java
String sql = "SELECT balance FROM accounts WHERE balance >= ?";
try (PreparedStatement ps = connection.prepareStatement(sql)) {
    ps.setBigDecimal(1, new BigDecimal("500.00"));
    try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            System.out.println(rs.getBigDecimal("balance"));
        }
    }
}
```

The `?` is a parameter rather than text concatenated into SQL. This separates user-supplied values from SQL syntax and helps prevent SQL injection. This snippet is a teaching example, not the exact DAO code or an authorization-safe balance inquiry for a particular customer.

### Commit and rollback

A transfer requires at least two balance changes and a transaction history update. If one statement succeeds but another fails, committing the partial result would be incorrect.

```java
// Conceptual JDBC transaction pattern (not a verbatim LedgerX method).
connection.setAutoCommit(false);
try {
    // Read/lock applicable account rows.
    // Validate sufficient funds and other business rules.
    // Update balances and record the transaction.
    connection.commit();
} catch (SQLException | RuntimeException ex) {
    connection.rollback();
    throw ex;
}
```

In a complete implementation, connections and statements must be closed, rollback errors must be handled without losing the original failure, and connection settings restored if a connection is reused. A connection failure during `commit()` can leave the outcome uncertain; inspect history before retrying.

### ACID properties

| Property | Simple meaning | Example in LedgerX |
|---|---|---|
| Atomicity | All changes succeed or none do | Both transfer balances and the associated operation record are committed together |
| Consistency | A successful operation respects integrity rules | Valid relationships and applicable constraints remain satisfied |
| Isolation | Concurrent transactions do not incorrectly interfere | Conflicting balance changes are coordinated using row locks |
| Durability | Committed records persist | MySQL retains committed data across normal application restarts |

ACID depends on correct transaction boundaries and transactional database configuration; it is not a guarantee against every possible software or storage failure.

## Complete CLI walkthrough

### Before logging in

```text
LEDGERX | JAVA BANKING SIMULATOR
Local demo only - no real money

1. Register   2. Login   0. Exit
```

**Register (1):** Enter a demo name, unique email and password of at least eight characters. The application hashes the password and creates a simulated bank account. The account identifier is generated by the application; it is not a real bank account number.

**Login (2):** Enter the registered email and password. The authentication layer retrieves the customer's stored password representation and verifies the supplied password. Successful authentication opens the banking menu for that customer. A wrong password must not authorize banking operations.

**Exit (0):** Closes the application. The MySQL records remain available for future sessions.

### After logging in

```text
1. Deposit   2. Withdraw   3. Transfer
4. Balance   5. History    6. Export CSV
0. Logout
```

The examples below use imaginary accounts A and B. The INR 500 deposit matches the supplied screenshot; subsequent transactions are illustrative, not recorded test runs. Terminal wording may differ for operations not shown in the supplied screenshots.

### [1] Deposit — add simulated funds

```text
Choose: 1
Deposit amount (INR): 500
Transaction committed. Reference: <generated UUID>
Available: INR 500.00
```

If account A starts at INR 0.00, adding INR 500.00 produces INR 500.00. The service validates the amount, coordinates the balance update and transaction recording, and commits on success. A failed database operation should not leave a partial deposit.

```text
Old balance + Deposit = New balance
       0.00 +  500.00 =      500.00
```

### [2] Withdraw — remove simulated funds

Example: withdraw INR 200 from A after the deposit.

```text
Choose: 2
Withdrawal amount (INR): 200
Expected balance: INR 300.00
```

The service checks the available balance using transactional protection. If the balance is sufficient, it subtracts the amount and records the operation. If a customer tries to withdraw INR 400 from the remaining INR 300, the operation must fail without changing the balance.

### [3] Transfer — move funds to another demo account

Register a second demo customer B. Assume A has INR 300 and B has INR 0. Enter B's actual simulated account number and transfer INR 100.

```text
Choose: 3
Recipient account: <account B number>
Transfer amount (INR): 100
Expected A balance: INR 200.00
Expected B balance: INR 100.00
```

Both changes belong to one database transaction. A transfer must not subtract from A without adding to B. If an update fails, rollback protects the original state.

```mermaid
flowchart TD
    A[Enter recipient and amount] --> B[Validate input and accounts]
    B --> C[Begin database transaction]
    C --> D[Lock applicable account rows]
    D --> E{Sufficient funds?}
    E -- No --> R[Rollback and report failure]
    E -- Yes --> F[Debit sender]
    F --> G[Credit recipient]
    G --> H[Record operation reference]
    H --> I[Commit transaction]
    I --> J[Display success]
    F -. Database error .-> R
    G -. Database error .-> R
    H -. Database error .-> R
```

The flowchart illustrates the intended transaction logic, not a verified statement order or exact exception-handling implementation.

### [4] Balance — read available funds

```text
Choose: 4
Expected available balance: INR 200.00
```

The application reads the account's current balance from MySQL. This is a read operation, not a deposit or withdrawal. The current value remains available after closing and reopening the program.

### [5] History — inspect recent transactions

The history menu displays the latest 20 transactions. A conceptual account A statement after the examples above is:

| Operation | Change (INR) | Resulting balance (INR) |
|---|---:|---:|
| Deposit | +500.00 | 500.00 |
| Withdrawal | -200.00 | 300.00 |
| Outgoing transfer | -100.00 | 200.00 |

This table explains the financial effect in chronological order; it is not a reproduction of the CLI columns or actual history ordering. Transaction references help identify committed operations.

### [6] Export CSV — save a transaction statement

Select option 6 to export up to the latest 10,000 transaction records. CSV can be opened in a spreadsheet application or a text editor. The following is a conceptual CSV layout; the actual exporter determines column names, output location and ordering.

```csv
operation,amount_inr,reference
DEPOSIT,500.00,R1
WITHDRAWAL,200.00,R2
TRANSFER_OUT,100.00,R3
```

The sample operation labels and references are illustrative. An export reads transaction records and writes a file; it does not move money or change balances. Keep statements containing private information out of public repositories.

**[0] Logout:** Return to the registration/login menu. Select 0 again to exit.

## Transaction logic and algorithms

### 1. Exact monetary arithmetic

Money must be represented with decimal precision rather than binary floating-point arithmetic. Java `BigDecimal` is appropriate for this purpose, together with MySQL exact decimal storage. The original documentation confirms exact decimal money; the following code illustrates the technique, rather than quoting the implementation.

```java
BigDecimal balance = new BigDecimal("500.00");
BigDecimal withdrawal = new BigDecimal("200.00");
if (withdrawal.signum() <= 0 || balance.compareTo(withdrawal) < 0) {
    throw new IllegalArgumentException("Invalid amount or insufficient funds");
}
BigDecimal remaining = balance.subtract(withdrawal); // 300.00
```

Use decimal values parsed from strings, and apply the project's documented precision and validation rules. Unlike `double`, decimal arithmetic can represent values such as 0.10 exactly.

### 2. Transactional balance updates

For a transfer of INR 500 between A and B:

```text
                     BEFORE        AFTER
Account A          5,000.00     4,500.00
                        |            ^
                        +-- 500 -->  |
Account B          1,000.00     1,500.00
Total              6,000.00     6,000.00
```

The combined balance remains INR 6,000. Deposits and withdrawals, by contrast, simulate money entering or leaving the system. This conservation check is useful when testing transfers.

### 3. Row locking and concurrency

Consider two simultaneous withdrawals of INR 400 from an account holding INR 500. Without appropriate locking, both requests might read INR 500 and independently approve the withdrawal. With transactional row locking, a competing request waits for the first transaction to finish, then checks the current balance.

```mermaid
sequenceDiagram
    participant A as Transaction A
    participant DB as Account row
    participant B as Transaction B
    A->>DB: Acquire lock; read 500
    B->>DB: Request lock (waits)
    A->>DB: Withdraw 400; commit
    DB-->>B: Lock available; read 100
    B->>B: Reject withdrawal of 400
    B->>DB: Rollback and release lock
```

A conventional MySQL locking read uses `SELECT ... FOR UPDATE` inside a transaction. Exact SQL and lock acquisition order should be checked in the DAO source. Locking multiple accounts in a consistent order is a common way to reduce deadlock risk; it does not eliminate all deadlocks. This is database concurrency, not a claim that LedgerX's interactive CLI itself runs a Java thread pool.

### 4. UUID generation and transaction history

A UUID is a globally distinctive identifier with an extremely low collision probability. LedgerX returns a UUID reference for committed banking operations. References make troubleshooting and history inspection easier. They do not, by themselves, guarantee idempotency or prevent repeated requests from executing twice.

### 5. Database lookups and data structures

A relational table can be thought of as a mapping from identifiers to records. This conceptual map helps explain why keys and relationships matter:

```text
Customer C1 ----> Account A ----> Transaction R1
                         |------> Transaction R2
                         +------> Transaction R3 (transfer to B)
Customer C2 ----> Account B -----^ 
```

This is a logical relationship diagram, not a claim that the application uses a Java `HashMap` for persistence. MySQL manages physical indexes. Many InnoDB indexes use B-tree-family structures to avoid scanning every row for indexed lookups. Whether a particular query uses an index depends on the actual schema and optimizer; use `SHOW INDEX FROM accounts;` and `EXPLAIN` to inspect the real database. LedgerX is primarily a database-backed transaction project rather than a custom DSA search engine.

## Security and validation

### Password hashing: PBKDF2-HMAC-SHA256

A password is not stored as plaintext. PBKDF2 applies a password-based key derivation process with a salt and repeated computation, making offline password guessing more expensive. During login, the supplied password is processed with the stored salt and compatible parameters and checked against the stored representation.

```text
Registration: password + random salt + work factor --> PBKDF2 --> stored hash representation
Login:        entered password + stored parameters --> PBKDF2 --> compare with stored value
```

A salt is not a secret; it helps prevent identical passwords from automatically yielding identical stored hashes. Hashing is not encryption, and a hash is not decrypted during login. The exact work factor and encoding are defined in `security/Passwords.java`; they are not available in the supplied README.

| Protection | Purpose |
|---|---|
| Salted password derivation | Avoid plaintext password storage |
| Prepared statements | Separate SQL syntax from values |
| Amount and balance validation | Reject invalid transactions and overdrafts |
| Foreign keys and checks | Protect database integrity |
| Row locks and transactions | Coordinate conflicting balance changes |
| Dedicated database user | Limit database privileges |
| Private `db.properties` | Keep credentials out of Git |

These protections make the project a useful demonstration, not a production-ready banking platform. Use invented account data and strong demo passwords. A terminal without Java Console support may echo password input.

## Windows quick start

### 1. Install prerequisites once
- JDK 17 or newer (check `java -version` and `javac -version`).
- MySQL Community Server 8.0.16+ (8.4 LTS is a good choice), and optionally MySQL Workbench.
- Either Maven or a MySQL Connector/J driver JAR. No special environment is needed.
- MySQL Community downloads: https://dev.mysql.com/downloads/mysql/
- Connector/J: https://dev.mysql.com/downloads/connector/j/
- Maven (optional): https://maven.apache.org/download.cgi

### 2. Create the database
Start your local MySQL server. In MySQL Workbench, connect as the database administrator and open `database/schema.sql`, then execute the script. It creates the `ledgerx` database and three tables; it does not delete existing records. Alternatively, in Windows CMD, from the project folder: `mysql -u root -p < database\schema.sql` (if mysql is on PATH).

Create a dedicated local application user using the following SQL in Workbench, replacing the placeholder with your own strong password. Do not use the example password. Run this as a database administrator, not inside LedgerX.

```sql
CREATE USER 'ledgerx_app'@'localhost' IDENTIFIED BY 'REPLACE_WITH_A_STRONG_PASSWORD';
GRANT SELECT, INSERT ON ledgerx.customers TO 'ledgerx_app'@'localhost';
GRANT SELECT, INSERT ON ledgerx.accounts TO 'ledgerx_app'@'localhost';
GRANT UPDATE (balance) ON ledgerx.accounts TO 'ledgerx_app'@'localhost';
GRANT SELECT, INSERT ON ledgerx.transactions TO 'ledgerx_app'@'localhost';
```

If this user already exists, use its existing password or manage it in MySQL; do not recreate it blindly.

### 3. Configure the Java connection
Copy `db.properties.example` to `db.properties` (in PowerShell: `Copy-Item db.properties.example db.properties`). Edit the copy:

```properties
db.url=jdbc:mysql://localhost:3306/ledgerx
db.user=ledgerx_app
db.password=YOUR_MYSQL_PASSWORD
```

Use your actual password. In Java properties syntax, a literal backslash must be doubled. Alternatively set `LEDGERX_DB_URL`, `LEDGERX_DB_USER`, `LEDGERX_DB_PASSWORD` environment variables; they override file values. `db.properties` is excluded from Git. Keep it private. This app is designed for localhost only.

### 4. Build and run (choose one method)

**A. Without Maven (simple Windows method)**
Download the platform-independent MySQL Connector/J archive once, extract the driver `.jar`, and place it in the project's `lib` folder. Open the project in VS Code and use its terminal:

```powershell
.\build.bat
.\run.bat
```

For later launches, run `.\run.bat` directly. Rebuild with `.\build.bat` after changing source files.

**B. With Maven**
```powershell
mvn clean package
java -jar target/ledgerx-1.0.0.jar
```

Maven downloads the JDBC dependency on the first build. The shaded JAR contains it. Run from the project root so the app finds `db.properties`. `run.bat` also uses that JAR if present. Use `mvn clean package` again after editing the code when running the Maven JAR.

### 5. Try a complete transfer test
1. Register two demo customers (use invented email addresses and passwords).
2. Log in to the first account and deposit INR 5,000.
3. Log in to the second account, deposit INR 1,000, and copy its account number.
4. Log in to the first account and transfer INR 500 to the second.
5. First balance: INR 4,500. Second balance: INR 1,500.
6. Try sending INR 10,000; the transfer should fail and both balances remain unchanged.
7. View history or export a CSV file. Logout with 0; choose 0 again to exit.


## Project structure
```
src/main/java/com/ledgerx/
  Main.java                 Entry point
  config/Database.java      JDBC connection and transaction wrapper
  model/                    Customer, Account, Transaction, TransactionType
  dao/                      CustomerDao, AccountDao, TransactionDao
  service/                  AuthService, BankService
  security/Passwords.java   Password hashing and verification
  util/                     Money, StatementExporter
  ui/ConsoleUI.java         Terminal menu
src/test/java/com/ledgerx/   UnitChecks, IntegrationChecks
database/schema.sql         MySQL tables and constraints
docs/                        Beginner guide, architecture and README screenshots
lib/                         Driver location for manual build
pom.xml                      Optional Maven build
build.bat, run.bat, test.bat  Windows scripts
db.properties.example        Connection template
```


## Testing and troubleshooting
Run `.\test.bat` for offline unit checks. These are Java main-method tests, not JUnit; no database or external dependency is necessary for them.

Run `.\test.bat integration` with a separate disposable local database configured in `db.properties`, the schema installed, and the JDBC driver present. For example, make a copy of schema.sql replacing `ledgerx` with `ledgerx_test`, run that copy, and grant an isolated test user equivalent privileges on `ledgerx_test`. The test creates two new uniquely named demo accounts and leaves them in the test database. It checks login, balances, overdraft rejection, forced SQL rollback, and concurrent transfers. Never use a real or important database. The test code is included, but it has not been run against a live MySQL server in the generation environment.

### Common setup problems

| Problem | What to check |
|---|---|
| `java` or `javac` not recognized | JDK installation and PATH |
| Connector/J not found | Correct JDBC driver JAR in `lib`, or build using Maven |
| Connection refused | MySQL service running, host and port correct |
| Access denied | Username, password and grants for the correct MySQL server |
| Unknown database or table | Execute `database/schema.sql` on the intended server |
| Authentication plugin error | Use a modern compatible Connector/J driver; do not weaken authentication blindly |
| Account balance not updated | Check the operation result and transaction history before retrying |

If more than one MySQL installation exists, verify which server is listening on port 3306. Apache is not required for this Java CLI application. Never publish your database passwords or real account details in screenshots.

### Validation status

The original README reports compilation with `javac --release 17` and **16 passed offline unit checks**. Maven packaging, Windows batch scripts and live MySQL integration tests were not executed in the original generation environment. The supplied screenshots separately show a successful Windows launch, registration, login and INR 500 deposit. This documentation revision does not rerun or expand those tests.

## Skills and interview preparation

| Skill | How LedgerX demonstrates it |
|---|---|
| Core Java and OOP | Models, services, DAOs, utilities, CLI |
| JDBC and SQL | Parameterized queries, persistent relational data |
| Database design | Entity relationships and constraints |
| Transaction management | Commit, rollback, exact money arithmetic |
| Concurrency concepts | Database row locking and concurrent-transfer test design |
| Security | Salted password hashing, least-privilege setup |
| File handling | CSV transaction statements |
| Testing and documentation | Unit and integration test entry points, setup guide |

**Common interview questions**

1. **Why JDBC instead of storing records in arrays?** JDBC provides access to persistent relational data and database transactions; arrays disappear when the process ends unless explicitly saved.
2. **Why use three tables?** Customers, accounts and transactions represent different responsibilities and can be related through keys.
3. **What happens if crediting the recipient fails?** A correctly scoped transaction rolls back the debit and other uncommitted changes.
4. **Why use `BigDecimal`?** It supports exact decimal arithmetic, avoiding typical binary floating-point money errors.
5. **What is a DAO?** A Data Access Object encapsulates persistence operations so services do not have to manage raw SQL details.
6. **How are passwords protected?** Salted PBKDF2-HMAC-SHA256 hashing, rather than plaintext storage.
7. **How are simultaneous withdrawals handled?** Database transactions and row locks coordinate competing changes to the same balance.
8. **Why use a UUID?** To identify an operation independently of customer and account identifiers.
9. **Is LedgerX a real bank?** No. It is an educational local simulator with no payment integration.

### Suggested resume description

> Developed LedgerX, a Core Java CLI banking simulator using JDBC and MySQL, with customer authentication, simulated deposits, withdrawals and transfers, ACID transaction management, prepared statements, salted PBKDF2 password hashing and CSV statement export. Included offline unit checks and database integration test scenarios.

## Limitations and future improvements

This is a demo, not a production bank. Deposits and withdrawals simulate external cash movement. It has no real payment integration, GUI, web API, MFA, rate limiting, account recovery, full double-entry ledger, tamper-evident audit, idempotency keys, automatic retry policy or regulatory compliance. A connection failure during commit can make its outcome uncertain; check history before retrying. CSV export is limited to the latest 10,000 rows. A terminal without Java Console support can echo password input. Use demo data and a local database. Never publish database credentials or expose MySQL to the internet.

Possible future extensions (not implemented): a web dashboard, REST API, more extensive integration tests, an append-only double-entry ledger, stronger authentication and idempotent transaction requests. Keep any public demo isolated and use simulated money only.

---

**Documentation scope:** This README is based on the original project README and two supplied terminal screenshots. Architecture diagrams, SQL/Java teaching snippets and unobserved transaction examples are conceptual; exact schema columns, method signatures, locking order and implementation details should be checked in the original source files. No Java code, database schema, configuration or executable has been modified.
