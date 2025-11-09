package dev.emeka.bulktransactionservice.service.impl;

import dev.emeka.bulktransactionservice.client.TransactionServiceClient;
import dev.emeka.bulktransactionservice.payload.dto.TransactionResponseDTO;
import dev.emeka.bulktransactionservice.payload.dto.TransactionsDTO;
import dev.emeka.bulktransactionservice.payload.request.BulkTransactionRequest;
import dev.emeka.bulktransactionservice.payload.response.BulkTransactionResponse;
import dev.emeka.bulktransactionservice.payload.response.TransactionServiceResponse;
import dev.emeka.bulktransactionservice.service.BulkTransactionService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BulkTransactionServiceImpl implements BulkTransactionService {

    private final TransactionServiceClient transactionServiceClient;
    private final MeterRegistry meterRegistry;

    private final ExecutorService executorService = Executors.newFixedThreadPool(10);

    @Override
    public BulkTransactionResponse processBulkTransaction(BulkTransactionRequest request) {
        String batchId = request.getBatchId();
        log.info("=== Received bulk transaction request for batch: {} ===", batchId);
        log.info("Number of transactions: {}", request.getTransactions().size());

        try {
            Timer.Sample sample = Timer.start(meterRegistry);

            validateUniqueTransactionIds(request);

            log.info("⚡ Starting parallel processing of {} transactions", request.getTransactions().size());

            List<CompletableFuture<TransactionResponseDTO>> futures = request.getTransactions().stream()
                    .map(transaction -> CompletableFuture.supplyAsync(
                            () -> processTransaction(transaction, request.getBatchId()),
                            executorService)).toList();

            List<TransactionResponseDTO> results = futures.stream()
                    .map(CompletableFuture::join).toList();
            recordMetrics(results);
            sample.stop(Timer.builder("bulk.transaction.processing.time")
                    .description("Time taken to process bulk transactions")
                    .register(meterRegistry));

            log.info("Batch {} processing complete!", request.getBatchId());
            long successCount = results.stream()
                    .filter(r -> "SUCCESS".equals(r.getStatus())).count();
            long failedCount = results.size() - successCount;

            log.info("╔════════════════════════════════════════════════════════╗");
            log.info("║ Batch {}    completed                                  ║", request.getBatchId());
            log.info("║ Success: {}  |  Failed: {}                             ║", successCount, failedCount);
            log.info("╚════════════════════════════════════════════════════════╝");

            return BulkTransactionResponse.builder()
                    .batchId(request.getBatchId())
                    .results(results).build();
        }finally {
            MDC.remove(batchId);
        }
    }

    private TransactionResponseDTO processTransaction(TransactionsDTO transaction, @NotBlank(message = "Batch ID is required") String batchId) {
        String txnId = transaction.getTransactionId();

        try {
            MDC.put("transactionId", txnId);
            log.info("  → Processing transaction {} in batch {} (from: {}, to: {}, amount: {})",
                    txnId, batchId,
                    transaction.getFromAccount(),
                    transaction.getToAccount(),
                    transaction.getAmount());

            // Call the client (which has @Retry and @CircuitBreaker)
            TransactionServiceResponse response = transactionServiceClient.processTransaction(transaction);

            if (response != null && response.isSuccess()) {
                log.info("  ✓ Transaction {} SUCCESS", txnId);
                return TransactionResponseDTO.success(txnId);
            } else {
                String reason = response != null ? response.getMessage() : "Unknown error";
                log.warn("  ✗ Transaction {} FAILED: {}", txnId, reason);
                return TransactionResponseDTO.failure(txnId, reason);
            }
        } catch (Exception e) {
            log.error("  ✗ Transaction {} ERROR: {}", txnId, e.getMessage());
            return TransactionResponseDTO.failure(txnId, "Processing error: " + e.getMessage());
        }finally {
            MDC.remove(batchId);
        }
    }


    private void validateUniqueTransactionIds(BulkTransactionRequest request) {
        Set<String> uniqueIds = new HashSet<>();
        List<TransactionsDTO> transactions = request.getTransactions();
        String batchId = request.getBatchId();
        List<String> duplicates = transactions.stream()
                .map(TransactionsDTO::getTransactionId)
                .filter(id -> !uniqueIds.add(id))
                .collect(Collectors.toList());

        if (!duplicates.isEmpty()) {
            String message = String.format(
                    "Duplicate transaction IDs found in batch %s: %s", batchId,
                    String.join(", ", duplicates));
            log.error("✗ {}", message);
            throw new IllegalArgumentException(message);
        }

        log.info("✓ All {} transaction IDs are unique", transactions.size());
    }


    private void recordMetrics(List<TransactionResponseDTO> results) {
        long successCount = results.stream()
                .filter(r -> "SUCCESS".equals(r.getStatus()))
                .count();
        long failureCount = results.size() - successCount;

        // Increment Prometheus counters
        Counter.builder("bulk.transactions.success")
                .description("Number of successful transactions")
                .register(meterRegistry)
                .increment(successCount);

        Counter.builder("bulk.transactions.failed")
                .description("Number of failed transactions")
                .register(meterRegistry)
                .increment(failureCount);

        log.info("📊 Metrics recorded - Success: {}, Failed: {}", successCount, failureCount);
    }
}
