package com.bank.exception;

/**
 * Custom Exception for insufficient balance in bank transactions.
 */
public class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String message) {
        super(message);
    }
}
