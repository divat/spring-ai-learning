
package com.dhivakar.ai.service;

import com.dhivakar.ai.config.AIModelRouter;
import com.dhivakar.ai.dto.CreateAIConversationRequest;
import com.dhivakar.ai.dto.CreateAIConversationResponse;
import com.dhivakar.ai.dto.CreateAIRequest;
import com.dhivakar.ai.dto.CreateAIResponse;
import com.dhivakar.ai.dto.ExpenseClassification;
import com.dhivakar.ai.dto.IdentifiedIntent;
import com.dhivakar.ai.dto.IntentIdentificationResponse;
import com.dhivakar.ai.dto.IntentIdentificationStatus;
import com.dhivakar.ai.service.intent.IntentCapability;
import com.dhivakar.ai.service.intent.IntentRouter;
import com.dhivakar.ai.tools.ExpenseTools;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.Session;
import org.springframework.ai.session.SessionAttributes;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
public class AIService {
         
    private static final Logger logger = LoggerFactory.getLogger(AIService.class);
    private static final String CLIENT_SERVICE = "clientService";

    private final SessionService sessionService;
    private final ChatClient chatClient;
    private final AIModelRouter aiModelRouter;
    private final ExpenseTools expenseTools;
    private final IntentIdentificationService intentIdentificationService;

    private final IntentRouter intentRouter;

    @Value("classpath:/prompts/expense-classification.st")
    private Resource expenseClassificationTemplate;

    @Value("${spring.ai.ollama.chat.model}")
    private String chatModelName;

    public AIService(
            SessionService sessionService,
            ChatClient chatClient,
            AIModelRouter aiModelRouter,
            ExpenseTools expenseTools,
            IntentIdentificationService intentIdentificationService,
            IntentRouter intentRouter) {

        this.sessionService = sessionService;
        this.chatClient = chatClient;
        this.aiModelRouter = aiModelRouter;
        this.expenseTools = expenseTools;
        this.intentIdentificationService = intentIdentificationService;
        this.intentRouter = intentRouter;
    }

    /**
     * Initiate a conversation
     * @param request
     * @return
     */
    public CreateAIConversationResponse createConversation(
            CreateAIConversationRequest request) {

        logger.atInfo().addKeyValue("userId", request.userId()).addKeyValue("serviceName", request.clientService()).log();;

        Session session = sessionService.create(
                CreateSessionRequest.builder()
                        .metadata(
                                SessionAttributes.PRINCIPAL_NAME,
                                request.userId()
                        )
                        .metadata(
                                SessionAttributes.AGENT_MODEL,
                                chatModelName
                        )
                        .metadata(
                                CLIENT_SERVICE,
                                request.clientService()
                        )
                        .build()
        );

        return new CreateAIConversationResponse(
                session.id(),
                request.userId(),
                request.clientService()
        );
    }

        /**
         * Conversation messages with conversation ID
         * 
         * @param conversationId
         * @param request
         * @return
         */
        public CreateAIResponse sendMessage(
                String conversationId,
                CreateAIRequest request) {

        // 1. Retrieve conversation
        Session session = sessionService.findById(conversationId);

        if (session == null) {
                throw new IllegalArgumentException(
                        "Conversation not found"
                );
        }

        // 2. Validate conversation ownership
        String owner = SessionAttributes.principalName(session);

        String clientService =
                (String) session.metadata().get(CLIENT_SERVICE);

        if (!request.userId().equals(owner)
                || !request.clientService().equals(clientService)) {

                throw new SecurityException(
                        "You are not authorized to access this conversation"
                );
        }

        // 3. Identify user intent
        IntentIdentificationResponse intentResponse =
                intentIdentificationService.identifyIntent(
                        conversationId,
                        request.message()
                );

        // 4. Handle clarification BEFORE capability execution
        if (intentResponse.status()
                == IntentIdentificationStatus.CLARIFICATION_REQUIRED) {

                return new CreateAIResponse(
                        conversationId,
                        intentResponse.clarificationQuestion()
                );
        }

        // 5. Handle unsupported requests
        if (intentResponse.status()
                == IntentIdentificationStatus.UNSUPPORTED) {

                return new CreateAIResponse(
                        conversationId,
                        "Sorry, this request is outside the capabilities "
                                + "currently supported by this application."
                );
        }

        // 6. Execute identified capabilities
        StringBuilder response = new StringBuilder();

        for (IdentifiedIntent identifiedIntent : intentResponse.intents()) {

                IntentCapability capability =
                        intentRouter.route(identifiedIntent.name());

                CreateAIResponse capabilityResponse =
                        capability.execute(
                                conversationId,
                                intentResponse.resolvedRequest(),
                                intentResponse.parameters()
                        );

                if (!response.isEmpty()) {
                        response.append("\n\n");
                }

                response.append(capabilityResponse.response());
        }

        // 7. Return combined capability response
        return new CreateAIResponse(
                conversationId,
                response.toString()
        );
        }


    /**
     * Expense classification
     * @param conversationId
     * @param description
     * @return
     */
    public ExpenseClassification classifyExpense(
        String conversationId,
        String description) {

        PromptTemplate promptTemplate =
                new PromptTemplate(expenseClassificationTemplate);

        String systemPrompt = promptTemplate.render(
                Map.of("description", description)
        );

        return chatClient.prompt()
                .system(systemPrompt)
                .advisors(
                        SessionAdvisors.session(conversationId)
                )
                .call()
                .entity(ExpenseClassification.class);
    }
}
