package dev.emeka.bulktransactionservice.client;

import dev.emeka.bulktransactionservice.payload.dto.TransactionsDTO;
import dev.emeka.bulktransactionservice.payload.request.TransactionServiceRequest;
import dev.emeka.bulktransactionservice.payload.response.TransactionServiceResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
@RequiredArgsConstructor
public class TransactionServiceClient {
    
    private final RestTemplate restTemplate;
    
    @Value("${transaction.service.url}")
    private String transactionServiceUrl;
    
    /**
     * Process a single transaction with full resilience
     */
    @Retry(name = "transactionService", fallbackMethod = "processTransactionFallback")
    @CircuitBreaker(name = "transactionService", fallbackMethod = "processTransactionFallback")
    public TransactionServiceResponse processTransaction(TransactionsDTO transaction) {
        String txnId = transaction.getTransactionId();
        
        log.info("→ Calling Transaction Service for txn: {}", txnId);
        
        // Convert to mock service format
        TransactionServiceRequest request = new TransactionServiceRequest(
                transaction.getTransactionId(),
                transaction.getFromAccount(),
                transaction.getToAccount(),
                transaction.getAmount()
        );
        
        // Set headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<TransactionServiceRequest> entity = new HttpEntity<>(request, headers);
        
        // Make HTTP call
        ResponseEntity<TransactionServiceResponse> response = restTemplate.postForEntity(
                transactionServiceUrl, entity, TransactionServiceResponse.class);
        
        TransactionServiceResponse responseBody = response.getBody();
        
        log.info("← Transaction Service responded for txn {}: {}", 
                txnId, responseBody != null && responseBody.isSuccess() ? "SUCCESS" : "FAILED");
        
        return responseBody;
    }
    
    /**
     * Fallback method - called when all retries fail or circuit is open
     */
    private TransactionServiceResponse processTransactionFallback(
            TransactionsDTO transaction, 
            Exception e) {
        
        String txnId = transaction.getTransactionId();
        
        log.error("✗ FALLBACK triggered for transaction {}: {}", txnId, e.getMessage());
        
        return new TransactionServiceResponse(
                txnId, false, "Service temporarily unavailable: " + e.getMessage());
    }
}