package org.brava.features.processPayment;

public record ProcessPaymentResponse(
        String transactionId,
        String status,
        String message
) {}