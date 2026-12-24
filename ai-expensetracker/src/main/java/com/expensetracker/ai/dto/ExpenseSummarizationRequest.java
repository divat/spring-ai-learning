package com.expensetracker.ai.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public record ExpenseSummarizationRequest(

    @NotEmpty (message = "At least one expense is required")
    List<@Valid ExpenseSummaryDto> expenses

) {}
