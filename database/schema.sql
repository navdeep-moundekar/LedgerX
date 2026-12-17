-- MySQL 8.0.16+ / 8.4. Run as a local database administrator.
CREATE DATABASE IF NOT EXISTS ledgerx CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE ledgerx;
CREATE TABLE IF NOT EXISTS customers (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(254) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS accounts (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  account_number CHAR(16) NOT NULL UNIQUE,
  customer_id BIGINT NOT NULL UNIQUE,
  balance DECIMAL(19,2) NOT NULL DEFAULT 0.00 CHECK (balance >= 0),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_account_customer FOREIGN KEY (customer_id) REFERENCES customers(id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS transactions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  reference_id CHAR(36) NOT NULL UNIQUE,
  type ENUM('DEPOSIT','WITHDRAWAL','TRANSFER') NOT NULL,
  from_account_id BIGINT NULL,
  to_account_id BIGINT NULL,
  amount DECIMAL(19,2) NOT NULL CHECK (amount > 0),
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT fk_tx_from FOREIGN KEY (from_account_id) REFERENCES accounts(id),
  CONSTRAINT fk_tx_to FOREIGN KEY (to_account_id) REFERENCES accounts(id),
  CONSTRAINT ck_tx_shape CHECK ((type='DEPOSIT' AND from_account_id IS NULL AND to_account_id IS NOT NULL) OR (type='WITHDRAWAL' AND from_account_id IS NOT NULL AND to_account_id IS NULL) OR (type='TRANSFER' AND from_account_id IS NOT NULL AND to_account_id IS NOT NULL AND from_account_id <> to_account_id)),
  INDEX idx_tx_from (from_account_id, id), INDEX idx_tx_to (to_account_id, id)
) ENGINE=InnoDB;
-- Optional: create a restricted local application user. Change the password first.
-- CREATE USER 'ledgerx_app'@'localhost' IDENTIFIED BY 'REPLACE_WITH_A_STRONG_PASSWORD';
-- GRANT SELECT, INSERT ON ledgerx.customers TO 'ledgerx_app'@'localhost';
-- GRANT SELECT, INSERT ON ledgerx.accounts TO 'ledgerx_app'@'localhost';
-- GRANT UPDATE (balance) ON ledgerx.accounts TO 'ledgerx_app'@'localhost';
-- GRANT SELECT, INSERT ON ledgerx.transactions TO 'ledgerx_app'@'localhost';
