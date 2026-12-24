
package com.dhivakar.ai.service.tokenizer;

import ai.djl.huggingface.tokenizers.Encoding;
import ai.djl.huggingface.tokenizers.HuggingFaceTokenizer;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

//Counts token
@Service
public class QwenTokenizerService {

    @Value("${app.ai.tokenizer.path}")
    private String tokenizerPath;

    private HuggingFaceTokenizer tokenizer;

    @PostConstruct
    public void initialize() {
        try {
            ClassPathResource resource =
                    new ClassPathResource(tokenizerPath);

            try (InputStream inputStream = resource.getInputStream()) {
                Map<String, String> options = new HashMap<>();
                options.put("truncation", "false");
                options.put("padding", "false");

                tokenizer = HuggingFaceTokenizer.newInstance(
                        inputStream,
                        options
                );
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to load Qwen tokenizer from: " + tokenizerPath,
                    e
            );
        }
    }

    public int countTokens(String text) {

        if (text == null || text.isBlank()) {
            return 0;
        }

        Encoding encoding = tokenizer.encode(text, false, false);

        return encoding.getIds().length;
    }

    @PreDestroy
    public void close() {
        if (tokenizer != null) {
            tokenizer.close();
        }
    }
}
