package com.expensetracker.mcpserver.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class McpSessionLoggingFilter extends OncePerRequestFilter {

    private static final Logger log =
            LoggerFactory.getLogger(McpSessionLoggingFilter.class);

    private static final String SESSION_HEADER = "Mcp-Session-Id";

    private static final Pattern JSON_RPC_METHOD =
            Pattern.compile("\"method\"\\s*:\\s*\"([^\"]+)\"");

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        ContentCachingRequestWrapper wrappedRequest =
                new ContentCachingRequestWrapper(request, 0);

        String sessionId = request.getHeader(SESSION_HEADER);

        log.info(
                "========== MCP REQUEST START | HTTP={} | URI={} | SESSION={} ==========",
                request.getMethod(),
                request.getRequestURI(),
                sessionId != null ? sessionId : "NEW SESSION / NOT PROVIDED"
        );

        try {
            filterChain.doFilter(wrappedRequest, response);
        } finally {

            byte[] requestBody = wrappedRequest.getContentAsByteArray();

            String body = new String(
                    requestBody,
                    StandardCharsets.UTF_8
            );

            Matcher matcher = JSON_RPC_METHOD.matcher(body);

            String rpcMethod = matcher.find()
                    ? matcher.group(1)
                    : "NOT APPLICABLE / NOT FOUND";

            String responseSessionId =
                    response.getHeader(SESSION_HEADER);

            log.info(
                    "========== MCP REQUEST END | HTTP={} | JSON-RPC={} | REQUEST SESSION={} | RESPONSE SESSION={} ==========",
                    response.getStatus(),
                    rpcMethod,
                    sessionId != null ? sessionId : "NOT PROVIDED",
                    responseSessionId != null
                            ? responseSessionId
                            : "NOT PROVIDED"
            );
        }
    }
}
