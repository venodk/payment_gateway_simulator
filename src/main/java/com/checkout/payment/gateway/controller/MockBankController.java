package com.checkout.payment.gateway.controller;

import com.checkout.payment.gateway.model.AcquiringBankRequest;
import com.checkout.payment.gateway.model.AcquiringBankResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * A simple mock bank simulator controller to be used when Docker is not available.
 * This simulates the behavior of the external acquiring bank.
 * It should be run as a separate Spring Boot application on port 8080.
 */
@RestController
@RequestMapping("/payments")
public class MockBankController {

  private static final Logger LOG = LoggerFactory.getLogger(MockBankController.class);

    @PostMapping
    public ResponseEntity<AcquiringBankResponse> processPayment(@RequestBody AcquiringBankRequest request) {
        // Basic validation for required fields as per bank simulator spec
        if (request == null || request.getCardNumber() == null || request.getCardNumber().isEmpty() ||
            request.getExpiryDate() == null || request.getExpiryDate().isEmpty() ||
            request.getCurrency() == null || request.getCurrency().isEmpty() ||
            request.getAmount() == null || request.getCvv() == null || request.getCvv().isEmpty()) {
            LOG.error("Invalid request: {}", request);
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        char lastDigit = request.getCardNumber().charAt(request.getCardNumber().length() - 1);

        if (lastDigit == '0') {
            // Card number ends on zero -> 503 Service Unavailable
          LOG.error("response: SERVICE_UNAVAILABLE");
            return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
        } else if (lastDigit % 2 != 0) { // Odd number (1, 3, 5, 7, 9)
            // Card number ends on an odd number -> Authorized
            AcquiringBankResponse response = AcquiringBankResponse.builder()
                    .authorized(true)
                    .authorizationCode(UUID.randomUUID().toString())
                    .build();
          LOG.error("response: OK with auth code");
            return new ResponseEntity<>(response, HttpStatus.OK);
        } else { // Even number (2, 4, 6, 8)
            // Card number ends on an even number -> Unauthorized
            AcquiringBankResponse response = AcquiringBankResponse.builder()
                    .authorized(false)
                    .authorizationCode(null) // No auth code for declined
                    .build();
          LOG.error("response: OK without auth code");
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
    }
}
