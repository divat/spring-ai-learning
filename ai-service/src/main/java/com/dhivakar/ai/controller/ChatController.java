package com.dhivakar.ai.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dhivakar.ai.dto.ConversationMessage;
import com.dhivakar.ai.dto.ConversationRequest;
import com.dhivakar.ai.dto.ExpenseClassification;
import com.dhivakar.ai.dto.ExpenseClassificationRequest;

@RestController
@RequestMapping("/api/ai1")
public class ChatController {

    private final ChatClient chatClient;

    @Value("classpath:/prompts/expense-classification.st")
    private Resource expenseClassificationTemplate;

    @Value("classpath:/prompts/expense-assistant-system.st")
    private Resource expenseAssistantSystemTemplate;

    public ChatController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @PostMapping("/chat")
    public String chat(@RequestBody ChatRequest chatRequest) {
        return chatClient.prompt()
                    .user(chatRequest.message())
                    .call()
                    .content();
    }

    @PostMapping("/expenses/classify")
    public ResponseEntity<ExpenseClassification> classifyExpense(
            @RequestBody ExpenseClassificationRequest request) {

        /*String template = """
                You are an expense classification assistant.

                Your task is to classify an expense into exactly one of
                the following categories:

                - Food
                - Travel
                - Accommodation
                - Office Supplies
                - Entertainment
                - Other

                Expense description: {description}

                Return only the category name.
                Do not provide explanations.
                """;

        PromptTemplate promptTemplate = new PromptTemplate(template);*/

        PromptTemplate promptTemplate = new PromptTemplate(expenseClassificationTemplate);

        String prompt = promptTemplate.render(
                Map.of("description", request.description())
        );

        ExpenseClassification classification = chatClient.prompt()
                .user(prompt)
                .call()
                .entity(ExpenseClassification.class);

        return ResponseEntity.ok(classification);
    }

    @PostMapping("/conversation/test")
    public String testConversation(@RequestBody ConversationRequest request) {

        // 1. Construct the dynamic system instructions
        PromptTemplate systemTemplate =
                new PromptTemplate(expenseAssistantSystemTemplate);

        String systemInstructions = systemTemplate.render(
                Map.of(
                        "department", request.department(),
                        "role", request.role()
                )
        );

        // 2. Start constructing the conversation
        List<Message> messages = new ArrayList<>();

        messages.add(new SystemMessage(systemInstructions));

        // 3. Add previous conversation messages
        if (request.history() != null) {

            for (ConversationMessage historyMessage : request.history()) {

                switch (historyMessage.role().toLowerCase()) {

                    case "user" ->
                            messages.add(new UserMessage(historyMessage.content()));

                    case "assistant" ->
                            messages.add(new AssistantMessage(historyMessage.content()));

                    default ->
                            throw new IllegalArgumentException(
                                    "Unsupported conversation role: "
                                            + historyMessage.role()
                            );
                }
            }
        }

        // 4. Add the current user message
        messages.add(new UserMessage(request.message()));

        // 5. Construct the prompt
        Prompt prompt = new Prompt(messages);

        // 6. Invoke the LLM
        return chatClient.prompt(prompt)
                .call()
                .content();
    }

}

record ChatRequest(
    String message
) {}
