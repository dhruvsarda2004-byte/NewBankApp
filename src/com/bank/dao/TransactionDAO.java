package com.bank.dao;

import com.bank.model.TransactionRecord;
import com.bank.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * DAO to handle logging transaction history into the database.
 */
public class TransactionDAO {
    public void saveTransaction(TransactionRecord record) throws SQLException {
        String sql = "INSERT INTO transactions (transaction_type, amount, balance_after) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, record.getType());
            pstmt.setDouble(2, record.getAmount());
            pstmt.setDouble(3, record.getBalanceAfter());
            pstmt.executeUpdate();
        }
    }
}
