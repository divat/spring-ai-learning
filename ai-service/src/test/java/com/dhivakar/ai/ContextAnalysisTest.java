/*package com.dhivakar.ai;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.dhivakar.ai.service.context.ContextAnalysis;
import com.dhivakar.ai.service.context.ContextManager;

@SpringBootTest
public class ContextAnalysisTest {

    @Autowired
    private ContextManager contextManager;

    @Test
    void shouldRejectOversizedPrompt() {

        String systemPrompt = "You are an expense assistant.";

        String userMessage = "Show my food expenses. ".repeat(5000);

        ContextAnalysis analysis =
                contextManager.analyze(systemPrompt, userMessage);

        System.out.println("Input tokens: " + analysis.inputTokenCount());
        System.out.println("Available budget: " + analysis.availableInputBudget());
        System.out.println("Within budget: " + analysis.withinBudget());

        assertFalse(analysis.withinBudget());
    }

}*/
