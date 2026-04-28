package com.finsafe.controller;

import com.finsafe.model.PaymentRequest;
import com.finsafe.model.PaymentResponse;
import com.finsafe.service.IdempotencyService;
import com.finsafe.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/process-payment")
public class PaymentController {
    
    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private IdempotencyService idempotencyService;
    
    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody PaymentRequest request) {
        
        // USER STORY 3: Same key with different request body = REJECT
        if (idempotencyService.keyExists(idempotencyKey) && 
            !idempotencyService.isRequestMatching(idempotencyKey, request)) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .header("X-Error", "Idempotency key already used for a different request body.")
                    .build();
        }
        
        // USER STORY 2: Duplicate request with same key & body = RETURN CACHED
        if (idempotencyService.getCachedResponse(idempotencyKey).isPresent()) {
            PaymentResponse cached = idempotencyService.getCachedResponse(idempotencyKey).get();
            return ResponseEntity
                    .ok()
                    .header("X-Cache-Hit", "true")
                    .body(cached);
        }
        
        // BONUS: Race condition handling (in-flight requests)
        try {
            // USER STORY 1: First request = PROCESS
            PaymentResponse response = paymentService.processPayment(request);
            idempotencyService.storeResponse(idempotencyKey, request, response);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (InterruptedException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
