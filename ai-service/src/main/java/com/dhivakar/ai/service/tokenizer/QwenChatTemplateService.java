package com.dhivakar.ai.service.tokenizer;

import java.util.List;

import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Service;

//Formats message to send to Qwen chat template using DJL Qwen tokenizer
@Service
public class QwenChatTemplateService {

    public String format(String systemPrompt, List<Message> history ,String userMessage) {

        StringBuilder prompt = new StringBuilder();

        // Format system message
        prompt.append("<|im_start|>system\n");
        prompt.append(systemPrompt);
        prompt.append("<|im_end|>\n");

        for(Message message : history) {
            String role = switch (message.getMessageType()) {
                case USER -> "user";
                case ASSISTANT -> "assistant";
                default -> throw new IllegalArgumentException(
                    "Unsupported history message type: "
                            + message.getMessageType()
                );
            };

             prompt.append("<|im_start|>")
                .append(role)
                .append("\n")
                .append(message.getText())
                .append("<|im_end|>\n");
        }

        // Format user message
        prompt.append("<|im_start|>user\n");
        prompt.append(userMessage);
        prompt.append("<|im_end|>\n");

        // Assistant generation prefix
        prompt.append("<|im_start|>assistant\n");

        return prompt.toString();
    }
}