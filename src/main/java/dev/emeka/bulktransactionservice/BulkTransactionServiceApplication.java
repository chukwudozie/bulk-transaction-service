package dev.emeka.bulktransactionservice;

import dev.emeka.bulktransactionservice.payload.request.TransactionServiceRequest;
import dev.emeka.bulktransactionservice.payload.response.TransactionServiceResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Random;

@SpringBootApplication
@RestController
@RequestMapping("/api/v1")
@Slf4j

public class BulkTransactionServiceApplication {

    private final Random random = new Random();
    private int requestCount = 0;

    public static void main(String[] args) {
        SpringApplication.run(BulkTransactionServiceApplication.class, args);
        System.out.println("""
                ╔══════════════════════════════════════════════════════════════╗
                ║   Mock Transaction Service Started on Port 8081              ║
                ║   Endpoint: POST http://localhost:8081/api/v1/transactions   ║
                ╚══════════════════════════════════════════════════════════════╝
                """);
    }

    @PostMapping("/transactions")
    public ResponseEntity<TransactionServiceResponse> processTransaction(@RequestBody TransactionServiceRequest request) {
        requestCount++;

        log.info("═══════════════════════════════════════════════════════════");
        log.info("Request #{}: Transaction ID: {}", requestCount, request.getTransactionId());
        log.info("From: {} → To: {} | Amount: {}",
                request.getFromAccount(),
                request.getToAccount(),
                request.getAmount());

        try {
            Thread.sleep(100 + random.nextInt(400));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        boolean success = determineSuccess(request);
        String message = success ? "Transaction processed successfully" : getFailureReason(request);

        TransactionServiceResponse response = new TransactionServiceResponse(
                request.getTransactionId(), success, message);

        log.info("Response: {} - {}", success ? "SUCCESS ✓" : "FAILED ✗", message);
        log.info("═══════════════════════════════════════════════════════════");

        return ResponseEntity.ok(response);

    }


    private boolean determineSuccess(TransactionServiceRequest request) {
        if ("999".equals(request.getFromAccount())) {
            return false;
        }

        if ("000".equals(request.getToAccount())) {
            return false;
        }

        if (request.getAmount().compareTo(new BigDecimal("10000")) > 0) {
            return false;
        }
        return random.nextInt(10) != 0;
    }

    private String getFailureReason(TransactionServiceRequest request) {
        if ("999".equals(request.getFromAccount())) {
            return "Insufficient funds";
        }
        if ("000".equals(request.getToAccount())) {
            return "Invalid account number";
        }
        if (request.getAmount().compareTo(new BigDecimal("10000")) > 0) {
            return "Transaction amount exceeds limit";
        }
        return "Transaction declined";
    }
}
