package com.dhivakar.ai.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class LoggingTestController {

    private static final Logger logger =
            LoggerFactory.getLogger(LoggingTestController.class);

    @GetMapping("/test/logging")
    public String testLogging() {

        logger.info("Request received");

        logger.info("Processing request");

        logger.info("Request processing completed");

        return "Logging test successful";
    }

}
