
package com.dhivakar.ai.controller;

import com.dhivakar.ai.dto.CreateAIConversationRequest;
import com.dhivakar.ai.dto.CreateAIConversationResponse;
import com.dhivakar.ai.dto.CreateAIRequest;
import com.dhivakar.ai.dto.CreateAIResponse;
import com.dhivakar.ai.dto.ExpenseClassification;
import com.dhivakar.ai.dto.ExpenseClassificationRequest;
import com.dhivakar.ai.dto.IntentIdentificationResponse;
import com.dhivakar.ai.service.AIService;
import com.dhivakar.ai.service.IntentIdentificationService;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    private static final Logger logger = LoggerFactory.getLogger(AIController.class);

    private final AIService conversationService;
    private final IntentIdentificationService intentIdentificationService;

    public AIController(AIService conversationService,
        IntentIdentificationService intentIdentificationService
    ) {
        this.conversationService = conversationService;
        this.intentIdentificationService = intentIdentificationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateAIConversationResponse createConversation(
            @RequestBody CreateAIConversationRequest request) {
        logger.info("AI conversation request received");
        return conversationService.createConversation(request);
    }

    @PostMapping("/{conversationId}/messages")
    public CreateAIResponse sendMessage(
            @PathVariable String conversationId,
            @RequestBody CreateAIRequest request) {

        return conversationService.sendMessage(
                conversationId,
                request
        );
    }

    @PostMapping("/{conversationId}/expense-classification")
    public ResponseEntity<ExpenseClassification> classifyExpense(
            @PathVariable String conversationId,
            @RequestBody ExpenseClassificationRequest request) {

        ExpenseClassification response = conversationService.classifyExpense(
                conversationId,
                request.description()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{conversationId}/intents/identify")
        public IntentIdentificationResponse identifyIntent(
                @PathVariable String conversationId,
                @RequestBody Map<String, String> request) {

        return intentIdentificationService.identifyIntent(
                conversationId, request.get("message")
        );
        }
}
