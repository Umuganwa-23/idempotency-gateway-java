# Idempotency Gateway - FinSafe Transactions

## Architecture Diagram

```mermaid
sequenceDiagram
    participant Client
    participant API as Idempotency Gateway
    participant Cache as Idempotency Service
    participant Payment as Payment Service
    
    Note over Client,Payment: First Request (New Transaction)
    Client->>API: POST /process-payment<br/>Header: Idempotency-Key: abc123<br/>Body: {amount:100, currency:"GHS"}
    API->>Cache: Check if key exists
    Cache-->>API: Not found
    API->>Payment: Process payment (2s delay)
    Payment-->>API: Payment response
    API->>Cache: Store response with key
    API-->>Client: 201 Created + Response
    
    Note over Client,Payment: Duplicate Request (Same Key)
    Client->>API: POST /process-payment<br/>Header: Idempotency-Key: abc123<br/>Body: {amount:100, currency:"GHS"}
    API->>Cache: Check if key exists
    Cache-->>API: Found cached response
    API-->>Client: 200 OK + Cached Response<br/>Header: X-Cache-Hit: true
    
    Note over Client,Payment: Fraud Attempt (Same Key, Different Body)
    Client->>API: POST /process-payment<br/>Header: Idempotency-Key: abc123<br/>Body: {amount:500, currency:"GHS"}
    API->>Cache: Check key & validate body
    Cache-->>API: Mismatch detected
    API-->>Client: 409 Conflict + Error Message
```

## Setup Instructions

### Prerequisites
- Java 17 or higher
- Maven (or use included Maven Wrapper)

### Installation & Running

```bash
# Clone the repository
git clone https://github.com/umuganwa-23/idempotency-gateway-java.git
cd idempotency-gateway-java

# Build and run
mvn spring-boot:run

# The server will start on http://localhost:8080
```

## API Documentation

### Endpoint: POST `/process-payment`

#### Headers
| Header | Required | Example |
|--------|----------|---------|
| Idempotency-Key | Yes | `550e8400-e29b-41d4-a716-446655440000` |

#### Request Body
```json
{
    "amount": 100,
    "currency": "GHS"
}
```

#### Responses

| Status | Scenario | Headers |
|--------|----------|---------|
| 201 Created | First successful request | None |
| 200 OK | Duplicate request (cached) | `X-Cache-Hit: true` |
| 409 Conflict | Same key, different request body | `X-Error: ...` |

#### Example Response Body
```json
{
    "status": "Charged 100.0 GHS",
    "amount": 100.0,
    "currency": "GHS"
}
```

## Testing the API

### Test 1: First Request (Should process with 2-second delay)
```bash
curl -X POST http://localhost:8080/process-payment \
  -H "Idempotency-Key: test-001" \
  -H "Content-Type: application/json" \
  -d '{"amount":100,"currency":"GHS"}'
```
**Expected:** 201 Created, response with "Charged 100 GHS"

### Test 2: Duplicate Request (Should return instantly from cache)
```bash
curl -X POST http://localhost:8080/process-payment \
  -H "Idempotency-Key: test-001" \
  -H "Content-Type: application/json" \
  -d '{"amount":100,"currency":"GHS"}'
```
**Expected:** 200 OK, header `X-Cache-Hit: true`, same response body

### Test 3: Same Key, Different Amount (Should be rejected)
```bash
curl -X POST http://localhost:8080/process-payment \
  -H "Idempotency-Key: test-001" \
  -H "Content-Type: application/json" \
  -d '{"amount":500,"currency":"GHS"}'
```
**Expected:** 409 Conflict, error message about key misuse

## Design Decisions

| Decision | Reason |
|----------|--------|
| **Spring Boot 3.2** | Industry standard for Java REST APIs |
| **ConcurrentHashMap** | Thread-safe in-memory storage (no external DB needed) |
| **In-memory caching** | Faster response times; production would use Redis |
| **2-second delay** | Simulates real payment processing latency |
| **409 Conflict** | Clearly indicates idempotency key violation |

## Developer's Choice Feature

**Feature Implemented:** Request Body Validation on Key Reuse

**Why this matters for a Fintech company:**
- Prevents fraud where bad actors try to use the same idempotency key to charge different amounts
- Maintains data integrity by ensuring one key maps to exactly one transaction
- Returns clear 409 error for debugging

**How it works:**
When a request arrives with an existing idempotency key, the system compares the new request body with the stored original request body. If they don't match exactly, the request is rejected.

## Submission Checklist

- [x] Public repository
- [x] Architecture diagram in README
- [x] Original instructions removed
- [x] API documentation complete
- [x] Code compiles and runs
- [x] All 3 user stories implemented
- [x] Race condition bonus handled
- [x] Developer's Choice feature added
