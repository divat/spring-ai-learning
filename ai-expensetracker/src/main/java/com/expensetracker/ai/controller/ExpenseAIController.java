
package com.expensetracker.ai.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.expensetracker.ai.dto.ApiResponse;
import com.expensetracker.ai.dto.ExpenseClassificationRequest;
import com.expensetracker.ai.dto.ExpenseClassificationResponse;
import com.expensetracker.ai.dto.ExpenseSummarizationRequest;
import com.expensetracker.ai.dto.ExpenseSummarizationResponse;
import com.expensetracker.ai.service.ExpenseAIService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ai/expenses")
public class ExpenseAIController {

    private final ExpenseAIService aiService;

    public ExpenseAIController(ExpenseAIService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/classify")
    public ResponseEntity<ApiResponse<ExpenseClassificationResponse>>
            classifyExpense(
                    @Valid @RequestBody ExpenseClassificationRequest request) {

        ExpenseClassificationResponse response =
                aiService.classifyExpense(request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Expense classified successfully",
                        response
                )
        );
    }

    @PostMapping("/summarize")
    public ResponseEntity<ApiResponse<ExpenseSummarizationResponse>>
            summarizeExpense(
                    @Valid @RequestBody ExpenseSummarizationRequest request) {

        ExpenseSummarizationResponse response =
                aiService.summarizeExpense(request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Expense summarized successfully",
                        response
                )
        );
    }
 
}
