package com.expensetracker.mcpserver.dto;

public record ExpenseMcpResponse<T>(
        boolean success,
        String code,
        String message,
        T data
) {

        public static <T> ExpenseMcpResponse<T> success(T data) {
                return  new ExpenseMcpResponse<>(
                        true, "SUCCESS", "Request completed successfully", data);
        }

        public static <T> ExpenseMcpResponse<T> failure(
            String code, String message) {

                return new ExpenseMcpResponse<>(
                        false, code, message, null
                );
        }

}