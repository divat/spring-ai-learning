package com.dhivakar.ai.service.capability.summarization;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import com.dhivakar.ai.dto.CreateAIResponse;
import com.dhivakar.ai.dto.ExpenseQueryContext;
import com.dhivakar.ai.service.intent.IntentCapability;

@Service
public class ExpenseSummarizationIntentService implements IntentCapability {

    private final ChatClient chatClient;

    public ExpenseSummarizationIntentService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Value("${classpath:/prompts/capabilities/expense/summarization.st}")
    private Resource summarizationprompt;


    @Override
    public CreateAIResponse execute(String conversationId, String message, ExpenseQueryContext context) {
       String answer = chatClient.prompt()
                            .system(summarizationprompt)
                            .user(message)
                            .advisors(
                                SessionAdvisors.session(conversationId)
                            )
                            .call()
                            .content();

        return new CreateAIResponse(
            conversationId,
            "Expense summarization capability received the LLM answer : " + answer
        );
    }

}
