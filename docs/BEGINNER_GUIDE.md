# LedgerX: understand it from zero

## 1. What are we building?
A bank simulator. A customer registers, receives an account number, logs in and can deposit simulated money, withdraw it or transfer it to another demo account. The database remembers everything when the application closes.

## 2. How Java talks to SQL
Java contains the rules. MySQL stores the information. JDBC is the bridge between them. `Connection` opens the bridge; `PreparedStatement` carries a SQL command and its parameters; `ResultSet` holds the returned rows. `executeQuery()` reads rows; `executeUpdate()` changes them. Try-with-resources closes database resources automatically.

## 3. Architecture
User -> ConsoleUI -> AuthService / BankService -> DAO -> JDBC -> MySQL.
Models carry data between layers. The service owns the transaction boundary; DAOs use the same connection for the entire transaction. A DAO must not independently commit part of a money transfer.

## 4. Three tables
Customers: identity and salted password hash. Accounts: unique account number and current balance, linked to one customer. Transactions: reference, amount, type, sender/receiver and time. Primary keys uniquely identify rows; foreign keys connect rows. Unique keys prevent duplicate email/account numbers. Check constraints reject invalid amounts, balances and transaction shapes.

## 5. Algorithms
There is no machine learning algorithm. This is a database-backed system. The important logic is balance validation, atomic transfer, ordered row locking, secure password hashing and generating reference IDs.
- Deposit: validate positive amount; lock account; add money; insert transaction; commit.
- Withdraw: validate amount; lock account; check balance; subtract; insert transaction; commit.
- Transfer: validate destination and amount; find sender and recipient; lock both accounts by ascending internal ID; read current balances; check funds and capacity; debit sender; credit recipient; insert transfer record; commit. Any ordinary SQL/business exception before commit rolls back the transaction.
- Authentication: find email using parameterized SQL; derive a PBKDF2 hash with saved salt and iterations; compare hashes.
- Statement: query latest transactions where your account is sender or recipient; export CSV.

## 6. ACID in simple words
Atomicity: both halves of a transfer succeed or both are undone.
Consistency: the balance cannot become negative, amounts are positive, and account references exist.
Isolation: transactions lock relevant account rows before updating them; other balance-changing operations wait for the locks.
Durability: InnoDB persists committed changes subject to database durability configuration.

## 7. Why BigDecimal?
A floating point number like double can represent 0.1 imprecisely. BigDecimal stores exact decimal amounts. SQL uses DECIMAL(19,2). We reject zero, negative, excessive precision and overflow.

## 8. Why row locking?
Imagine two simultaneous withdrawals of 800 against a balance of 1000. Without locks they could both see the old balance. With SELECT ... FOR UPDATE, the first transaction locks that row, updates it and commits. The second reads the new balance 200 and rejects the withdrawal. Transfers lock both accounts in the same ascending ID order to reduce deadlocks. Database errors are reported, not automatically retried.

## 9. OOP and other concepts
Encapsulation: private fields and service dependencies. Abstraction: callers invoke services rather than write SQL. Composition: services contain DAO objects. Records: immutable data carriers. Enum: restricted set of transaction types. Try-with-resources: closes connections, statements and result sets. UUID: unique transaction reference. PreparedStatement: binds input separately from SQL syntax.

## 10. Example interview answer
LedgerX is a Java banking simulator using JDBC and MySQL. It supports registration, login, deposits, withdrawals, money transfers and transaction statements. I separated the UI, services, DAOs and models. Transfers use a shared JDBC connection, row-level locks and commit/rollback to keep balances and transaction history consistent. I use BigDecimal and DECIMAL for precise monetary calculations, parameterized queries and salted password hashing. This is an educational prototype, not a real bank.
