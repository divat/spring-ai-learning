package com.dhivakar.ai.service;

import com.dhivakar.ai.dto.*;
import com.dhivakar.ai.exception.ContextBudgetExceededException;
import com.dhivakar.ai.service.context.ContextAnalysis;
import com.dhivakar.ai.service.context.ContextManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
public class IntentIdentificationService {

    private static final Logger log = LoggerFactory.getLogger(IntentIdentificationService.class);

    private final ChatClient chatClient;
    private final ContextManager contextManager;

    @Value("classpath:/prompts/intent/identification.st")
    private Resource intentPrompt;

    public IntentIdentificationService(ChatClient chatClient,
        ContextManager contextManager
    ) {
        this.chatClient = chatClient;
        this.contextManager = contextManager;
    }

    /**
     * Identify the intent for user input
     * 
     * @param conversationId
     * @param message
     * @return
     */
    public IntentIdentificationResponse identifyIntent(String conversationId, String message) {

        String supportedIntents = Arrays.stream(AIIntent.values())
                .map(Enum::name)
                .toList()
                .toString();

        PromptTemplate promptTemplate = new PromptTemplate(intentPrompt);

        String systemPrompt = promptTemplate.render();
        String systemMessage = systemPrompt.formatted(supportedIntents);

        //Context manager
        ContextAnalysis analysis = contextManager.analyze(conversationId ,systemMessage, message);

        log.info("Conversation ID: {}", conversationId);
        log.info("Input tokens: {}", analysis.inputTokenCount());
        log.info("Available budget: {}", analysis.availableInputBudget());
        log.info("Within budget: {}", analysis.withinBudget());

        if(!analysis.withinBudget()) {
             throw new ContextBudgetExceededException(
                analysis.inputTokenCount(), analysis.availableInputBudget()
            );
        }

        LLMIntentIdentificationResponse llmResponse =
                chatClient.prompt()
                        .system(systemMessage)
                        .user(message)
                        .advisors(
                            SessionAdvisors.session(conversationId)
                         )
                        .call()
                        .entity(LLMIntentIdentificationResponse.class);

         System.out.println("RAW LLM RESPONSE ====> " + llmResponse);

       /*  String rawResponse = chatClient.prompt()
        .system(systemPrompt.formatted(supportedIntents))
        .user(message)
        .advisors(SessionAdvisors.session(conversationId))
        .call()
        .content();

        return rawResponse;*/
       return validateAndNormalize(llmResponse);    
    }

    /**
     * 
     * @param response
     * @return
     */
    private IntentIdentificationResponse validateAndNormalize(
        LLMIntentIdentificationResponse response) {

    if (response == null || response.status() == null) {
        return unsupportedResponse();
    }

    IntentIdentificationStatus status;

    try {
        status = IntentIdentificationStatus.valueOf(
                response.status().trim().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException exception) {
        return unsupportedResponse();
    }

    if (status == IntentIdentificationStatus.UNSUPPORTED) {
        return unsupportedResponse();
    }

    if (status == IntentIdentificationStatus.CLARIFICATION_REQUIRED) {

        if (response.clarificationQuestion() == null
                || response.clarificationQuestion().isBlank()) {
            return unsupportedResponse();
        }

        return new IntentIdentificationResponse(
                status,
                List.of(),
                response.clarificationQuestion(),
                null,
                response.resolvedRequest()
        );
    }

    // IDENTIFIED validation starts here.

    String resolvedRequest = response.resolvedRequest();

    if (resolvedRequest == null || resolvedRequest.isBlank()) {
        return unsupportedResponse();
    }

    List<LLMIdentifiedIntent> rawIntents =
            response.intents() == null ? List.of() : response.intents();

    if (rawIntents.isEmpty()) {
        return unsupportedResponse();
    }

    List<IdentifiedIntent> identifiedIntents = rawIntents.stream()
            .filter(Objects::nonNull)
            .filter(intent -> intent.name() != null)
            .map(intent -> {
                try {
                    AIIntent aiIntent = AIIntent.valueOf(
                            intent.name().trim().toUpperCase(Locale.ROOT));

                    return new IdentifiedIntent(aiIntent, intent.reason());

                } catch (IllegalArgumentException exception) {
                    return null;
                }
            })
            .filter(Objects::nonNull)
            .toList();

    if (identifiedIntents.size() != rawIntents.size()) {
        return unsupportedResponse();
    }

    // Validate parameters for EXPENSE_QUERY.
    boolean hasExpenseQuery = identifiedIntents.stream()
            .anyMatch(intent -> intent.name() == AIIntent.EXPENSE_QUERY);

    if (hasExpenseQuery) {
        ExpenseQueryContext context = response.parameters();

        if (context == null
                || context.category() == null
                || context.category().isBlank()
                || context.month() == null
                || context.month().isBlank()
                || context.year() == null
                || context.year().isBlank()) {

            return new IntentIdentificationResponse(
                    IntentIdentificationStatus.CLARIFICATION_REQUIRED,
                    List.of(),
                    "Please provide the expense category, month and year.",
                    null,
                    resolvedRequest
            );
        }
    }

    return new IntentIdentificationResponse(
            status,
            identifiedIntents,
            null,
            response.parameters(),
            resolvedRequest
    );
}

    /*private IntentIdentificationResponse validateAndNormalize(
            LLMIntentIdentificationResponse response) {

        System.out.println("LLM STATUS: " + response.status());
        System.out.println("LLM INTENTS: " + response.intents());
        System.out.println("LLM RESOLVED REQUEST: " + response.resolvedRequest());
        System.out.println("LLM REQUEST CONTEXT PARAMETERS : " +response.parameters());

        if (response == null || response.status() == null) {
            return unsupportedResponse();
        }

        IntentIdentificationStatus status;

        try {
            status = IntentIdentificationStatus.valueOf(
                    response.status().trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return unsupportedResponse();
        }

        String resolvedRequest = response.resolvedRequest();

        if (status == IntentIdentificationStatus.IDENTIFIED
                && (resolvedRequest == null || resolvedRequest.isBlank())) {
            return unsupportedResponse();
        }

        List<LLMIdentifiedIntent> rawIntents =
                response.intents() == null ? List.of() : response.intents();

        List<IdentifiedIntent> identifiedIntents = rawIntents.stream()
                .filter(intent -> intent.name() != null)
                .map(intent -> {
                    try {
                        AIIntent aiIntent = AIIntent.valueOf(
                                intent.name().trim().toUpperCase(Locale.ROOT));

                        return new IdentifiedIntent(aiIntent, intent.reason());

                    } catch (IllegalArgumentException exception) {
                        return null;
                    }
                })
                .filter(intent -> intent != null)
                .toList();

        boolean containsUnknownIntent =
                identifiedIntents.size() != rawIntents.size();

        if (containsUnknownIntent) {
            return unsupportedResponse();
        }

        if (status == IntentIdentificationStatus.IDENTIFIED
                && identifiedIntents.isEmpty()) {
            return unsupportedResponse();
        }

        if (status == IntentIdentificationStatus.CLARIFICATION_REQUIRED
                && (response.clarificationQuestion() == null
                || response.clarificationQuestion().isBlank())) {
            return unsupportedResponse();
        }

        if (status == IntentIdentificationStatus.UNSUPPORTED) {
            return unsupportedResponse();
        }

        return new IntentIdentificationResponse(
            status,
            identifiedIntents,
            response.clarificationQuestion(),
            response.parameters(),
            resolvedRequest
        );
    }*/

    private IntentIdentificationResponse unsupportedResponse() {
        return new IntentIdentificationResponse(
                IntentIdentificationStatus.UNSUPPORTED,
                List.of(),
                null,
                null,
                null
        );
    }
}