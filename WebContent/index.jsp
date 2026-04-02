<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Bank Transaction Simulator</title>
    <style>
        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f4f7f6; margin: 0; padding: 40px; }
        .container { background-color: white; padding: 30px; border-radius: 12px; box-shadow: 0 4px 6px rgba(0,0,0,0.1); width: 400px; margin: auto; }
        h2 { color: #2c3e50; text-align: center; }
        form { display: flex; flex-direction: column; gap: 15px; }
        label { font-weight: bold; }
        input, select { padding: 10px; border-radius: 6px; border: 1px solid #ccc; font-size: 16px; }
        button { background-color: #3498db; color: white; padding: 12px; border: none; border-radius: 6px; cursor: pointer; font-size: 18px; }
        button:hover { background-color: #2980b9; }
    </style>
</head>
<body>
    <div class="container">
        <h2>Bank Transaction Simulator</h2>
        <form action="TransactionServlet" method="POST">
            <label for="type">Transaction Type:</label>
            <select name="type" id="type" required>
                <option value="deposit">Deposit</option>
                <option value="withdraw">Withdraw</option>
            </select>
            
            <label for="amount">Amount:</label>
            <input type="number" step="0.01" name="amount" id="amount" placeholder="Enter amount" required>
            
            <button type="submit">Process Transaction</button>
        </form>
    </div>
</body>
</html>
