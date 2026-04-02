package com.bank.thread;

import com.bank.model.Account;
import com.bank.exception.InsufficientFundsException;

/**
 * Class implementing Runnable to handle withdrawal transactions.
 */
public class WithdrawalRunnable implements Runnable {
    private Account account;
    private double amount;
    private Exception error;

    public WithdrawalRunnable(Account account, double amount) {
        this.account = account;
        this.amount = amount;
    }

    @Override
    public void run() {
        try {
            account.withdraw(amount);
        } catch (InsufficientFundsException e) {
            this.error = e;
        }
    }

    public Exception getError() {
        return error;
    }
}
