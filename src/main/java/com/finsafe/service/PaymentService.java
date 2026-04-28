package com.finsafe.service;

import com.finsafe.model.PaymentRequest;
import com.finsafe.model.PaymentResponse;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {
    
    // REQUIRED: 2-second delay simulation
    public PaymentResponse processPayment(PaymentRequest request) throws InterruptedException {
        Thread.sleep(2000);  // Simulates payment processing
        return new PaymentResponse(
            "Charged " + request.getAmount() + " " + request.getCurrency(),
            request.getAmount(),
            request.getCurrency()
        );
    }
}
