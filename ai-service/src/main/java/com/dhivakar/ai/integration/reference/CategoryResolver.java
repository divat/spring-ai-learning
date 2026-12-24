package com.dhivakar.ai.integration.reference;

import org.springframework.stereotype.Component;

import com.dhivakar.ai.integration.reference.dto.CategoryResponse;

import java.util.List;
import java.util.Locale;

@Component
public class CategoryResolver {

    private final ReferenceServiceClient referenceServiceClient;

    public CategoryResolver(ReferenceServiceClient referenceServiceClient) {
        this.referenceServiceClient = referenceServiceClient;
    }

    public String resolve(String input) {

        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("Category is required");
        }

        String normalizedInput = normalize(input);

        List<CategoryResponse> categories =
                referenceServiceClient.getCategories();

        List<CategoryResponse> matches = categories.stream()
                .filter(category ->
                        normalize(category.code()).equals(normalizedInput)
                        || normalize(category.name()).equals(normalizedInput)
                        || category.aliases() != null
                            && category.aliases().stream()
                                .map(this::normalize)
                                .anyMatch(normalizedInput::equals)
                )
                .toList();

        if (matches.isEmpty()) {
            throw new IllegalArgumentException(
                    "No matching expense category found: " + input
            );
        }

        if (matches.size() > 1) {
            throw new IllegalArgumentException(
                    "Ambiguous expense category: " + input
            );
        }

        return matches.getFirst().code();
    }

    private String normalize(String value) {
        return value.trim()
                .replaceAll("\\s+", " ")
                .toUpperCase(Locale.ROOT);
    }
}