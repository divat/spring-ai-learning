
package com.expensetracker.ai.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.expensetracker.ai.dto.OllamaGenerateOptions;
import com.expensetracker.ai.dto.OllamaGenerateRequest;
import com.expensetracker.ai.dto.OllamaGenerateResponse;
import com.expensetracker.ai.exception.OllamaClientException;

@Component
public class OllamaClient {

    private final RestClient restClient;

    public OllamaClient(RestClient ollamaRestClient) {
        this.restClient = ollamaRestClient;
    }

    public OllamaGenerateResponse generate(String model, String prompt) {

        OllamaGenerateOptions options = new OllamaGenerateOptions(0.0, 42);

        OllamaGenerateRequest request =
                new OllamaGenerateRequest(model, prompt, false, options);

        System.out.println("Print the prompt :: " + request.options());        
        System.out.println("Print the prompt :: " + request.prompt());

        try {

            OllamaGenerateResponse response = restClient.post()
                    .uri("/api/generate")
                    .body(request)
                    .retrieve()
                    .body(OllamaGenerateResponse.class);

            if (response == null || response.response() == null
                    || response.response().isBlank()) {
                throw new OllamaClientException(
                        "Ollama returned an empty response");
            }

            System.out.println("Raw Ollama response: " + response.response());

            return response;

        } catch (OllamaClientException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new OllamaClientException(
                    "Failed to communicate with Ollama",
                    exception);
        }
    }
}
