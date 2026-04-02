package com.bank.model;

import java.sql.Timestamp;

/**
 * Represents a single transaction entry for history logging.
 */
public class TransactionRecord {
    private int id;
    private String type;
    private double amount;
    private double balanceAfter;
    private Timestamp timestamp;

    public TransactionRecord(String type, double amount, double balanceAfter) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getType() { return type; }
    public double getAmount() { return amount; }
    public double getBalanceAfter() { return balanceAfter; }
    public Timestamp getTimestamp() { return timestamp; }
}
