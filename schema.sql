-- Create Database
CREATE DATABASE IF NOT EXISTS bank_db;

USE bank_db;

-- Table for transaction history
CREATE TABLE IF NOT EXISTS transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    transaction_type VARCHAR(20) NOT NULL,
    amount DOUBLE NOT NULL,
    balance_after DOUBLE NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Initial balance if needed (for simplicity, we'll initialize in the Account class)
