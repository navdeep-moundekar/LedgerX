# Architecture and design

```text
Main -> ConsoleUI
          |-> AuthService -> CustomerDao, AccountDao
          |-> BankService -> AccountDao, TransactionDao
                |                    |
                +----- Database -----+
                          |
                    JDBC / MySQL InnoDB
```

Each call to Database.transaction creates one connection with READ COMMITTED, disables auto-commit, invokes the operation, commits when complete, and rolls back if an SQL or runtime exception occurs. Reads use their own connection. All write operations use the same transaction connection for balance updates and ledger inserts. Register uses one transaction for customer and account creation. There is no hard-coded account ID in the UI; the logged-in customer determines the source account.

## Transfer sequence
- UI asks for recipient, amount and confirmation.
- Service validates inputs and loads account IDs.
- Service acquires row locks in ascending ID order.
- Service validates locked balances and computes both new values.
- DAO updates both account rows and inserts the transaction record.
- Database commits; UI shows reference. Before commit, any failure rolls back all changes.

## Data model
customers 1--1 accounts; accounts 1--many transactions (sender and/or receiver). Deposit has recipient only; withdrawal has sender only; transfer has both and they differ.

## Build and verification
`javac --release 17` compilation and 16 offline unit checks passed. IntegrationChecks is provided for a local disposable MySQL database; it has not been executed in the creation environment. Windows scripts and Maven packaging are unverified. This is a local learning project, not a security-audited banking system.
