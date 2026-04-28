package com.finsafe.service;

import com.finsafe.model.PaymentRequest;
import com.finsafe.model.PaymentResponse;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class IdempotencyService {
    
    // Stores: idempotency-key -> saved response
    private final Map<String, PaymentResponse> responseCache = new ConcurrentHashMap<>();
    
    // Stores: idempotency-key -> original request (for validation)
    private final Map<String, PaymentRequest> requestCache = new ConcurrentHashMap<>();
    
    // For race condition handling (bonus requirement)
    private final Map<String, CompletableFuture<PaymentResponse>> processingLocks = new ConcurrentHashMap<>();
    
    public Optional<PaymentResponse> getCachedResponse(String key) {
        return Optional.ofNullable(responseCache.get(key));
    }
    
    public void storeResponse(String key, PaymentRequest request, PaymentResponse response) {
        responseCache.put(key, response);
        requestCache.put(key, request);
    }
    
    public boolean keyExists(String key) {
        return responseCache.containsKey(key);
    }
    
    public boolean isRequestMatching(String key, PaymentRequest newRequest) {
        PaymentRequest original = requestCache.get(key);
        if (original == null) return false;
        return original.equals(newRequest);
    }
    
    // Race condition handling methods (BONUS requirement)
    public CompletableFuture<PaymentResponse> createLock(String key) {
        return processingLocks.computeIfAbsent(key, k -> new CompletableFuture<>());
    }
    
    public void completeLock(String key, PaymentResponse response) {
        CompletableFuture<PaymentResponse> lock = processingLocks.remove(key);
        if (lock != null && !lock.isDone()) {
            lock.complete(response);
        }
    }
    
    public void removeLock(String key) {
        processingLocks.remove(key);
    }
}
