package com.expensetracker.mcpserver.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;

import com.expensetracker.mcpserver.dto.ExpenseResponse;
import com.expensetracker.mcpserver.exception.ExpenseIntegrationException;
import com.expensetracker.mcpserver.exception.ExpenseServiceUnavailableException;

@Component
public class ExpenseServiceClient {

    public ExpenseResponse getExpenseById(Long expense) {
        
        try {

            throw new ResourceAccessException ("Connection refused: Expense Service unavailable");  
            
        } catch (ResourceAccessException e) {
            throw new ExpenseServiceUnavailableException(
                "Expense Service is temporarily unavailable",
                e
            );
        }catch (Exception e) {
            throw new ExpenseIntegrationException(
                 "Failed to retrieve expense from Expense Service",
                    e
            );
        }


    }

}
