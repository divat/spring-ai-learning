package com.dhivakar.ai;


import java.util.TimeZone;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.dhivakar.ai.service.rag.service.RagGenerationService;

@SpringBootTest
class RagGenerationServiceTest {

    @Autowired
    private RagGenerationService ragGenerationService;

    @Test
    void shouldGenerateResponseUsingContext() {

         TimeZone.setDefault(
                TimeZone.getTimeZone("Asia/Kolkata")
        );

        String question =
                "How should I manage my monthly food budget?";

        String context = """
                A personal budget is a financial plan.

                Estimate monthly income.
                Identify fixed expenses.
                Estimate variable expenses such as food.
                Set spending limits for different categories.

                If the monthly food budget is ₹8,000
                and actual spending reaches ₹6,000,
                the remaining budget is ₹2,000.

                Review recent transactions when overspending.
                """;

        String response =
                ragGenerationService.generate(question, context);

        System.out.println("Generated response:");
        System.out.println(response);
    }
}