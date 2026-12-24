package com.dhivakar.ai.service.context;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.session.SessionService;
import org.springframework.stereotype.Service;

import com.dhivakar.ai.service.tokenizer.QwenChatTemplateService;
import com.dhivakar.ai.service.tokenizer.QwenTokenizerService;

@Service
public class ContextManager {

        private static final Logger log = LoggerFactory.getLogger(ContextManager.class);

        private final QwenTokenizerService tokenizerService;
        private final QwenChatTemplateService chatTemplateService;
        private final ContextBudgetService budgetService;
        private final SessionService sessionService;

        public ContextManager(QwenTokenizerService qwenTokenizerService,
                        QwenChatTemplateService chatTemplateService,
                        ContextBudgetService contextBudgetService,
                        SessionService sessionService) {
                this.tokenizerService = qwenTokenizerService;
                this.chatTemplateService = chatTemplateService;
                this.budgetService = contextBudgetService;
                this.sessionService = sessionService;
        }

        public ContextAnalysis analyze(String conversationId, String systemPrompt, String userMessage) {

                List<Message> history = sessionService.getActiveMessages(conversationId);

                log.info("Conversation history message count: {}", history.size());

                history.forEach(message ->
                        log.info(
                                "History message type: {}, content length: {}",
                                message.getMessageType(),
                                message.getText().length()
                        )
                );

                String formattedFormat = chatTemplateService.format(
                                systemPrompt,
                                history,
                                userMessage);

                // 1. Format messages using Qwen chat template
                // String formattedPrompt = chatTemplateService.format(systemPrompt,
                // userMessage);

                // 2. Count tokens in formatted prompt
                int inputTokenCount = tokenizerService.countTokens(formattedFormat);

                // 3. Get available input budget
                int availableInputBudget = budgetService.getAvailableInputBudget();

                // 4. Validate context budget
                boolean withinBudget = budgetService.fitsWithinBudget(inputTokenCount);

                // 5. Return analysis
                return new ContextAnalysis(
                                inputTokenCount,
                                availableInputBudget,
                                withinBudget);
        }

}
