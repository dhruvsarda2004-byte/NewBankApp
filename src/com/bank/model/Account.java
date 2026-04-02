package com.bank.model;

import com.bank.exception.InsufficientFundsException;

/**
 * Account class with synchronized methods for thread-safe operations.
 */
public class Account {
    private double balance;

    public Account(double initialBalance) {
        this.balance = initialBalance;
    }

    // Synchronized deposit method
    public synchronized void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            System.out.println("Deposited: " + amount + " | Current Balance: " + balance);
        }
    }

    // Synchronized withdrawal method
    public synchronized void withdraw(double amount) throws InsufficientFundsException {
        if (amount > balance) {
            throw new InsufficientFundsException("Insufficient funds! Transaction failed.");
        }
        balance -= amount;
        System.out.println("Withdrawn: " + amount + " | Current Balance: " + balance);
    }

    public double getBalance() {
        return balance;
    }
}
