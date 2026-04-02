package com.bank.controller;

import com.bank.dao.TransactionDAO;
import com.bank.model.Account;
import com.bank.model.TransactionRecord;
import com.bank.thread.DepositThread;
import com.bank.thread.WithdrawalRunnable;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Controller to handle bank transactions via Servlets and Multithreading.
 */
@WebServlet("/TransactionServlet") // url mapping 
public class TransactionServlet extends HttpServlet {
    private static Account sharedAccount = new Account(1000.0); // Ek static variabvle initialize kiya which says that the initial balance is 1000 rs 
    private TransactionDAO transactionDAO = new TransactionDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String type = request.getParameter("type");
        String amountStr = request.getParameter("amount");
        String message = "";
        boolean transactionSuccess = false;

        try {
            double amount = Double.parseDouble(amountStr);

            // Step 1: Perform Transaction Logic (Multithreaded)
            if (type.equalsIgnoreCase("deposit")) {
                DepositThread depositThread = new DepositThread(sharedAccount, amount);
                depositThread.start();
                depositThread.join();
                message = "Successfully deposited: $" + amount;
                transactionSuccess = true;
            } else if (type.equalsIgnoreCase("withdraw")) {
                WithdrawalRunnable withdrawalRunnable = new WithdrawalRunnable(sharedAccount, amount);
                Thread withdrawThread = new Thread(withdrawalRunnable);
                withdrawThread.start();
                withdrawThread.join();

                if (withdrawalRunnable.getError() != null) {
                    message = withdrawalRunnable.getError().getMessage();
                    transactionSuccess = false;
                } else {
                    message = "Successfully withdrawn: $" + amount;
                    transactionSuccess = true;
                }
            } else {
                message = "Error: Invalid transaction type!";
            }

            // Step 2: Attempt Database Logging (Independent of Transaction Success UI)
            if (transactionSuccess) {
                try {
                    transactionDAO.saveTransaction(new TransactionRecord(type, amount, sharedAccount.getBalance()));
                } catch (SQLException e) {
                    // Do not overwrite the success message, just append a warning
                    message += " (Note: Transaction history could not be logged to database.)";
                    e.printStackTrace();
                }
            }

        } catch (NumberFormatException e) {
            message = "Error: Invalid numeric amount entered!";
            transactionSuccess = false;
        } catch (InterruptedException e) {
            message = "Error: Transaction interrupted.";
            transactionSuccess = false;
            e.printStackTrace();
        }

        request.setAttribute("message", message);
        request.setAttribute("success", transactionSuccess); // Pass the status flag
        request.setAttribute("balance", sharedAccount.getBalance());
        request.getRequestDispatcher("result.jsp").forward(request, response);
    }
}
