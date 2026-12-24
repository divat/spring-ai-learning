/* package com.dhivakar.ai.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.dhivakar.ai.service.mcp.McpChatOrchestrationService;

@Component
public class McpLLMChatRunner implements ApplicationRunner{

    private final McpChatOrchestrationService orchestrationService;

    public McpLLMChatRunner(McpChatOrchestrationService orchestrationService) {
        this.orchestrationService = orchestrationService;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {

        String question = "Show my food expenses and summarize it";

        String answer = orchestrationService.ask(question);

        System.out.println("Final AI Response: " + answer);

    }

}
 */