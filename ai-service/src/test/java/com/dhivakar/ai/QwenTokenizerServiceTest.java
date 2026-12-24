package com.dhivakar.ai;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.dhivakar.ai.service.tokenizer.QwenTokenizerService;

@SpringBootTest
public class QwenTokenizerServiceTest {

    @Autowired
    private QwenTokenizerService tokenizerService;

     @Test
    void shouldCountTokens() {

        String text = """
                You are an expense assistant.
                Show my food expenses for December 2026.
                """;

        int tokenCount = tokenizerService.countTokens(text);

        System.out.println("Input text: " + text);
        System.out.println("Qwen token count: " + tokenCount);


        System.out.println(tokenizerService.countTokens("Hello"));

        System.out.println(
            tokenizerService.countTokens("Show my food expenses. ".repeat(100))
        );

        System.out.println(
            tokenizerService.countTokens("Show my food expenses. ".repeat(5000))
        );
    } 

}
