package com.checkout.payment.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Mock Bank Simulator application.
 * This application should be run separately from the main Payment Gateway application.
 * It will listen on port 8080 by default (configured via application-mockbank.properties).
 */
@SpringBootApplication
public class MockBankSimulatorApplication {

    public static void main(String[] args) {
        // Set the Spring profile to 'mockbank' to pick up application-mockbank.properties
        System.setProperty("spring.profiles.active", "mockbank");
        SpringApplication.run(MockBankSimulatorApplication.class, args);
    }
}
