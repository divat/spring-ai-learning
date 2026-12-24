
package com.dhivakar.ai.config;

import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import org.springframework.ai.mcp.customizer.McpClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

@Configuration
public class GitHubMcpClientConfiguration {

    @Bean
    McpClientCustomizer<HttpClientStreamableHttpTransport.Builder>
    githubMcpHttpCustomizer() {

        return (name, builder) -> {

            if ("github-mcp-server".equals(name)) {

                String token = System.getenv("GITHUB_MCP_TOKEN");

                if (token == null || token.isBlank()) {
                    throw new IllegalStateException(
                            "GITHUB_MCP_TOKEN environment variable is missing");
                }

                builder.asyncHttpRequestCustomizer(
                        (requestBuilder, method, endpoint, body, context) -> {

                            requestBuilder.setHeader(
                                    "Authorization",
                                    "Bearer " + token
                            );

                            return Mono.just(requestBuilder);
                        }
                );
            }
        };
    }
}
