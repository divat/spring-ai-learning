package com.dhivakar.ai.test;

import org.springframework.stereotype.Component;

@Component
public class UPIPayment implements Payment {

    @Override
    public void processPayment() {
        System.out.println("Process UPI payment :: ");
    }

}
