package com.expensetracker.mcpserver.exception;

public class ExpenseIntegrationException extends  RuntimeException {

    public ExpenseIntegrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
