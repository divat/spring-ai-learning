package com.dhivakar.ai.test;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(havingValue = "true", name = "app.test.runner.true")
public class TestCommandLineRunner implements CommandLineRunner {

    private  final Payment payment;

    public TestCommandLineRunner(@Qualifier("UPIPayment") Payment payment) {
        this.payment = payment;
    }

    @Override
    public void run(String... args) throws Exception {
       
        payment.processPayment();

    }

}