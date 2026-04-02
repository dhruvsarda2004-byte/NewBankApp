<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Transaction Result</title>
    <style>
        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f4f7f6; margin: 0; padding: 40px; }
        .container { background-color: white; padding: 30px; border-radius: 12px; box-shadow: 0 4px 6px rgba(0,0,0,0.1); width: 400px; margin: auto; }
        h2 { color: #2c3e50; text-align: center; }
        p { font-size: 18px; margin: 10px 0; }
        .success { color: green; font-weight: bold; }
        .error { color: red; font-weight: bold; }
        a { display: block; text-align: center; margin-top: 20px; color: #3498db; text-decoration: none; }
        a:hover { text-decoration: underline; }
    </style>
</head>
<body>
    <div class="container">
        <h2>Transaction Result</h2>
        <%
            String message = (String) request.getAttribute("message");
            Boolean success = (Boolean) request.getAttribute("success");
            Double balance = (Double) request.getAttribute("balance");
        %>
        
        <p class="<%= (success != null && success) ? "success" : "error" %>">
            <%= message %>
        </p>
        
        <p>Current Account Balance: <strong>$<%= balance != null ? balance : "0.00" %></strong></p>
        
        <a href="index.jsp">Go Back to Transactions</a>
    </div>
</body>
</html>
