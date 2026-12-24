package com.dhivakar.ai.integration.reference.dto;

import java.util.List;

public record CategoryResponse(
        String code,
        String name,
        List<String> aliases
) {}