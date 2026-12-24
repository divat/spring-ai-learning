package com.dhivakar.ai.dto;

import java.util.List;

public record ConversationRequest(
        String message,
        String department,
        String role,
        List<ConversationMessage> history
) {}