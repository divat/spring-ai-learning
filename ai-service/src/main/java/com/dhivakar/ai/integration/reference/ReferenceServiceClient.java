
package com.dhivakar.ai.integration.reference;

import com.dhivakar.ai.integration.reference.dto.CategoryResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.List;

@Component
public class ReferenceServiceClient {

    private final RestClient restClient;

    public ReferenceServiceClient(
            RestClient.Builder restClientBuilder,
            @Value("${reference.service.base-url}") String baseUrl) {

        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .build();
    }

    public List<CategoryResponse> getCategories() {

        CategoryResponse[] categories = restClient.get()
                .uri("/api/categories")
                .retrieve()
                .body(CategoryResponse[].class);

        return categories == null
                ? List.of()
                : Arrays.asList(categories);
    }
}
