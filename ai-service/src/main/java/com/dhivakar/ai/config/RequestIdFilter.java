package com.dhivakar.ai.config;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RequestIdFilter extends OncePerRequestFilter {

    private static final String REQUEST_ID_HEADER = "X-Request-ID";
    private static final String MDC_REQUEST_ID = "requestId";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
       String requestId = resolveRequestId(
                request.getHeader(REQUEST_ID_HEADER));

        try {
            MDC.put(MDC_REQUEST_ID, requestId);

            response.setHeader(REQUEST_ID_HEADER, requestId);

            filterChain.doFilter(request, response);

        } finally {
            MDC.remove(MDC_REQUEST_ID);
        }
    }

    private String resolveRequestId(String incomingRequestId) {

        if (incomingRequestId != null
                && isValidUuid(incomingRequestId)) {
            return incomingRequestId;
        }

        return UUID.randomUUID().toString();
    }

    private boolean isValidUuid(String value) {

        try {
            return UUID.fromString(value)
                    .toString()
                    .equalsIgnoreCase(value);
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    
}
