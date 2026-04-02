# System Flow Analysis - Bank Transaction Simulator

This document provides a detailed technical breakdown of how the **Bank Transaction Simulator** handles requests, manages concurrency, and interacts with the database.

## 1. The MVC Flow
The application follows a strict **Model-View-Controller** architecture:

- **View**: `index.jsp` (Input form) and `result.jsp` (Output display).
- **Controller**: `TransactionServlet.java` (Orchestrates the process).
- **Model**: 
    - `Account.java`: Holds the account state and synchronization logic.
    - `TransactionRecord.java`: A Plain Old Java Object (POJO) to represent a single log entry.
    - `TransactionDAO.java`: Handles the low-level JDBC communication with MySQL.

---

## 2. Detailed Concept Implementation

### A. Servlets (The Controller)
The **`TransactionServlet`** is the entry point for all transaction requests.
- **Form Submission**: When a user clicks "Process Transaction", an HTTP POST request is sent to `@WebServlet("/TransactionServlet")`.
- **Request Parameters**: The servlet uses `request.getParameter("type")` and `request.getParameter("amount")` to retrieve user inputs.
- **Control Logic**: It determines whether to trigger a deposit or a withdrawal based on the input type.
- **Forwarding**: After processing, it uses `request.getRequestDispatcher("result.jsp").forward(request, response)` to send the user to the result page.

### B. Multithreading (The Concurrency)
Concurrency is demonstrated using two different Java threading techniques:
- **`DepositThread` extends `Thread`**:
  - We override the `run()` method to call `account.deposit(amount)`.
  - In the servlet, we call `.start()` to execute it asynchronously.
- **`WithdrawalRunnable` implements `Runnable`**:
  - This follows best practices as it doesn't limit the class from extending other classes.
  - The servlet wraps the `Runnable` in a `Thread` object: `new Thread(withdrawalRunnable).start()`.
- **Thread Joining**: We use `thread.join()` to ensure the servlet doesn't move to the "Result" page until the background thread has finished updating the balance.

### C. Synchronization (Thread Safety)
To prevent **Race Conditions** (where two threads try to update the same balance at once and corrupt data), we use the **`synchronized`** keyword in **`Account.java`**:
```java
public synchronized void deposit(double amount) { ... }
public synchronized void withdraw(double amount) { ... }
```
- Only one thread can have the "lock" on these methods at any given time.
- If a withdrawal is happening, a deposit thread must wait until the withdrawal is finished. This ensures the balance is always mathematically correct.

### D. Exception Handling
The system handles errors at three distinct layers:
1. **Validation Layer**: `NumberFormatException` is caught if the user enters text instead of a number.
2. **Business Logic Layer**: `InsufficientFundsException` (our **Custom Exception**) is thrown when a user tries to withdraw more than their balance.
3. **Infrastructure Layer**: `SQLException` is caught if the database is down, allowing the bank operation to succeed even if the logging fails.

### E. JDBC (Database Integration)
We use the **DAO (Data Access Object)** pattern for database operations:
- **Connection Utility**: `DBConnection.java` manages the `DriverManager` and connection strings.
- **History Logging**: `TransactionDAO.java` uses `PreparedStatement` to safely insert records:
  ```sql
  INSERT INTO transactions (transaction_type, amount, balance_after) VALUES (?, ?, ?)
  ```
- This separates SQL logic from your business logic, making the code much cleaner.

### F. JSP (Web View)
The JSPs use **Java snippets** to dynamically generate HTML:
- **`index.jsp`**: Pure HTML/CSS for a clean user interface.
- **`result.jsp`**: Uses `<%= request.getAttribute(...) %>` to retrieve data from the servlet and dynamically chooses CSS classes (`success` vs `error`) to style the response.

---

## Summary Sequence of Events
1. **User** submits form.
2. **Servlet** receives request and starts a **Thread**.
3. **Thread** calls a **synchronized** method on the **Account**.
4. **Account** updates balance or throws an **Exception**.
5. **Servlet** calls **DAO** to log the history via **JDBC**.
6. **Servlet** forwards the user to **result.jsp** to see the final outcome.
