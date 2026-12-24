
package com.dhivakar.ai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AIConfiguration {

    @Bean
    public ChatClient chatClient(
            ChatModel chatModel,
            SessionService sessionService) {

        return ChatClient.builder(chatModel)
                /*.defaultSystem("""
                        You are an AI assistant for an
                        expense management application.

                        Answer questions clearly.
                        Do not invent expense information.

                        Provide the expect output mentioned in input.
                        """)
                */.defaultAdvisors(
                        SessionAdvisors.builder(sessionService)
                                .build()
                )
                
                .build();
    }
}
