package com.dhivakar.ai.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.support.MethodArgumentNotValidException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ContextBudgetExceededException.class)
    public ResponseEntity<String> handleContextBudgetExceeded(
            ContextBudgetExceededException exception) {

        return ResponseEntity
                .status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleAll(        
            Exception ex,
            HttpServletRequest request
    ) {
       // logger.info("Exception occurred :: " +ex.getStackTrace());
        logger.atError().setMessage("Internal server error").addKeyValue("errorCode", "INTERNAL_SERVER_ERROR")
                                .addKeyValue("httpstatus", "500")
                                .setCause(ex)
                                .log();
                                
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Something went wrong");
    }

    // 400 Bad Request - Expected user error -> INFO or DEBUG
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidation(MethodArgumentNotValidException ex) {
        logger.info("Validation failed: {}", ex.getMessage());
        return ResponseEntity.badRequest().body("Invalid request parameters");
    }
}
