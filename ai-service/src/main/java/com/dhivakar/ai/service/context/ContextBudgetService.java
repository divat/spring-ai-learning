package com.dhivakar.ai.service.context;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ContextBudgetService {

    @Value("${app.ai.context.runtime-limit:4096}")
    private int runtimeContextLimit;

    @Value("${app.ai.context.output-reservation:1024}")
    private int outputReservation;

    @Value("${app.ai.context.safety-margin:256}")
    private int safetyMargin;

    public int getAvailableInputBudget() {
        return runtimeContextLimit
                - outputReservation
                - safetyMargin;
    }

    public boolean fitsWithinBudget(int inputTokenCount) {
        return inputTokenCount <= getAvailableInputBudget();
    }
    

}
