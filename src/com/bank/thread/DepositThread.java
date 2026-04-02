package com.bank.thread;

import com.bank.model.Account;

/**
 * Class extending Thread to handle deposit transactions.
 */
public class DepositThread extends Thread {
    private Account account;
    private double amount;

    public DepositThread(Account account, double amount) {
        this.account = account;
        this.amount = amount;
    }

    @Override
    public void run() {
        account.deposit(amount); // the amount is added into the account 
    }
}
