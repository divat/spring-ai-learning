package com.dhivakar.ai.service.rag.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class RagGenerationService {

    private final ChatClient chatClient;

    public RagGenerationService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public String generate(String question, String context) {

        return chatClient.prompt()

                .system("""
                        You are a helpful assistant for a personal
                        expense tracking and budgeting application.

                        Answer the user's question using the
                        information provided in the context.

                        If the context does not contain sufficient
                        information to answer the question, clearly
                        state that the information is unavailable.

                        Do not invent facts or unsupported information.
                        """)

                .user("""
                        Answer the following question using the
                        retrieved context.

                        Question:
                        %s

                        Retrieved Context:
                        %s
                        """.formatted(question, context))

                .call()
                .content();
    }
}

