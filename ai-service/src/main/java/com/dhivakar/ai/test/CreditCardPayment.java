package com.dhivakar.ai.test;

import org.springframework.stereotype.Component;

@Component
public class CreditCardPayment implements Payment {

    @Override
    public void processPayment() {
        System.out.println("Process Credit Card payment :: ");
    }

}
