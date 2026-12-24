package com.expensetracker.mcpserver.exception;

public class ExpenseServiceUnavailableException extends RuntimeException {

    public ExpenseServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }

}
