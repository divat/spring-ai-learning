/*package com.dhivakar.ai;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import com.dhivakar.ai.service.tokenizer.QwenChatTemplateService;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class QwenChatTemplateServiceTest {

    @Test
    void shouldFormatSystemAndUserMessages() {

        QwenChatTemplateService service =
                new QwenChatTemplateService();

        String systemPrompt = "You are an expense assistant.";

        String userMessage =
                "Show my food expenses for December 2026.";

        String formattedPrompt =
                service.format(systemPrompt, userMessage);

        System.out.println(formattedPrompt);

        assertTrue(formattedPrompt.contains("<|im_start|>system"));
        assertTrue(formattedPrompt.contains("<|im_start|>user"));
        assertTrue(formattedPrompt.contains("<|im_start|>assistant"));
    }
}*/