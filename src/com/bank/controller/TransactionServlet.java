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
 * Demonstrates the full Servlet Lifecycle: init(), service (doGet/doPost), and destroy().
 */
@WebServlet("/TransactionServlet") // url mapping 
public class TransactionServlet extends HttpServlet {
    private static Account sharedAccount; 
    private TransactionDAO transactionDAO;

    /**
     * INIT PHASE: Called once when the servlet is first loaded.
     * Perfect for one-time setup like DB objects or shared resources.
     */
    @Override
    public void init() throws ServletException {
        // Initialize the account with a starting balance of $1000 if not already set
        if (sharedAccount == null) {
            sharedAccount = new Account(1000.0);
        }
        // Initialize the DAO for database logging
        transactionDAO = new TransactionDAO();
        System.out.println("TransactionServlet init(): Resources initialized.");
    }

    /**
     * SERVICE PHASE (GET): Handles standard page visits.
     * Used here to show the current balance and the transaction form.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Pass the live balance to the JSP
        request.setAttribute("balance", sharedAccount.getBalance());
        // Forward to the index page so users can see the form
        request.getRequestDispatcher("index.jsp").forward(request, response);
    }

    /**
     * SERVICE PHASE (POST): Handles form submissions (Deposits/Withdrawals).
     * This processes the heavy logic and multithreading.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String type = request.getParameter("type");
        String amountStr = request.getParameter("amount"); // string because http sends text 
        String message = ""; // what jsp will show 
        boolean transactionSuccess = false; // flag

        try {
            double amount = Double.parseDouble(amountStr);

            // Using Multithreading for transaction logic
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

            // Database Logging (Independent of Transaction Success UI)
            if (transactionSuccess) {
                try {
                    transactionDAO.saveTransaction(new TransactionRecord(type, amount, sharedAccount.getBalance()));
                } catch (SQLException e) {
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

        // Prepare response and forward to result page
        request.setAttribute("message", message);
        request.setAttribute("success", transactionSuccess); 
        request.setAttribute("balance", sharedAccount.getBalance());
        request.getRequestDispatcher("result.jsp").forward(request, response);
    }

    /**
     * DESTROY PHASE: Called once before the servlet is taken out of service.
     * Used for cleaning up resources or logging shutdown events.
     */
    @Override
    public void destroy() {
        transactionDAO = null; // Mark for garbage collection
        System.out.println("TransactionServlet destroy(): Cleanup completed.");
    }
}
