
package com.dhivakar.ai.integration.expense;

import com.dhivakar.ai.integration.expense.dto.ExpenseSearchResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;

@Component
public class ExpenseServiceClient {

    private final RestClient restClient;

    public ExpenseServiceClient(
            RestClient.Builder restClientBuilder,
            @Value("${expense.service.base-url}") String baseUrl) {

        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .build();
    }

    public ExpenseSearchResponse searchExpenses(
            String categoryCode,
            LocalDate fromDate,
            LocalDate toDate) {

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/expenses/search")
                        .queryParam("categoryCode", categoryCode)
                        .queryParam("fromDate", fromDate)
                        .queryParam("toDate", toDate)
                        .build())
                .retrieve()
                .body(ExpenseSearchResponse.class);
    }
}
