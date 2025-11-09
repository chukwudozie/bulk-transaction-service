package dev.emeka.bulktransactionservice.service;

import dev.emeka.bulktransactionservice.client.TransactionServiceClient;
import dev.emeka.bulktransactionservice.payload.dto.TransactionsDTO;
import dev.emeka.bulktransactionservice.payload.request.BulkTransactionRequest;
import dev.emeka.bulktransactionservice.payload.response.BulkTransactionResponse;
import dev.emeka.bulktransactionservice.payload.response.TransactionServiceResponse;
import dev.emeka.bulktransactionservice.service.impl.BulkTransactionServiceImpl;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;

import static dev.emeka.bulktransactionservice.util.TransactionUtility.createRequest;
import static dev.emeka.bulktransactionservice.util.TransactionUtility.createTransaction;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BulkTransactionsServiceTest {
    @Mock
    private TransactionServiceClient transactionServiceClient;

    private MeterRegistry meterRegistry;
    private BulkTransactionService bulkTransactionService;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        bulkTransactionService = new BulkTransactionServiceImpl(
                transactionServiceClient,
                meterRegistry);
    }


    @Test
    void testProcessBulkTransactions_AllSuccessful() {
        BulkTransactionRequest request = createRequest("BATCH001",
                createTransaction("TX001", "100", "200", "100.00"),
                createTransaction("TX002", "300", "400", "200.00"));
        when(transactionServiceClient.processTransaction(any()))
                .thenReturn(new TransactionServiceResponse("TX001", true, "Success"))
                .thenReturn(new TransactionServiceResponse("TX002", true, "Success"));

        BulkTransactionResponse response = bulkTransactionService.processBulkTransaction(request);

        assertNotNull(response);
        assertEquals("BATCH001", response.getBatchId());
        assertEquals(2, response.getResults().size());
        assertTrue(response.getResults().stream()
                .allMatch(r -> "SUCCESS".equals(r.getStatus())));

        // Verify client was called twice
        verify(transactionServiceClient, times(2)).processTransaction(any());
    }

    @Test
    void testProcessBulkTransactions_PartialFailure() {
        // Arrange
        BulkTransactionRequest request = createRequest("BATCH002",
                createTransaction("TX001", "100", "200", "100.00"),
                createTransaction("TX002", "999", "400", "200.00"));

        // Mock: TX001 succeeds, TX002 fails
        when(transactionServiceClient.processTransaction(any()))
                .thenReturn(new TransactionServiceResponse("TX001", true, "Success"))
                .thenReturn(new TransactionServiceResponse("TX002", false, "Insufficient funds"));

        // Act
        BulkTransactionResponse response = bulkTransactionService.processBulkTransaction(request);

        // Assert
        assertEquals(2, response.getResults().size());
        assertEquals(1, response.getResults().stream()
                .filter(r -> "SUCCESS".equals(r.getStatus())).count());
        assertEquals(1, response.getResults().stream()
                .filter(r -> "FAILED".equals(r.getStatus())).count());

        // Check failed transaction has reason
        assertTrue(response.getResults().stream()
                .anyMatch(r -> "FAILED".equals(r.getStatus())
                        && "Insufficient funds".equals(r.getReason())));
    }

    @Test
    void testProcessBulkTransactions_CompleteFailure() {
        // Arrange
        BulkTransactionRequest request = createRequest("BATCH003",
                createTransaction("TX001", "999", "200", "100.00"),
                createTransaction("TX002", "999", "400", "200.00"));

        // Mock: All fail
        when(transactionServiceClient.processTransaction(any()))
                .thenReturn(new TransactionServiceResponse("TX001", false, "Insufficient funds"))
                .thenReturn(new TransactionServiceResponse("TX002", false, "Insufficient funds"));

        // Act
        BulkTransactionResponse response = bulkTransactionService.processBulkTransaction(request);

        // Assert
        assertEquals(2, response.getResults().size());
        assertTrue(response.getResults().stream()
                .allMatch(r -> "FAILED".equals(r.getStatus())));
    }

    @Test
    void testProcessBulkTransactions_DuplicateIds() {
        // Arrange
        BulkTransactionRequest request = createRequest("BATCH004",
                createTransaction("TX001", "100", "200", "100.00"),
                createTransaction("TX001", "300", "400", "200.00")); // Duplicate ID

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bulkTransactionService.processBulkTransaction(request)
        );

        assertTrue(exception.getMessage().contains("Duplicate transaction IDs"));
        assertTrue(exception.getMessage().contains("TX001"));

        // Verify client was never called
        verify(transactionServiceClient, never()).processTransaction(any());
    }

    @Test
    void testProcessBulkTransactions_ClientException() {
        // Arrange
        BulkTransactionRequest request = createRequest("BATCH005",
                createTransaction("TX001", "100", "200", "100.00"));

        // Mock: Client throws exception
        when(transactionServiceClient.processTransaction(any()))
                .thenThrow(new RuntimeException("Connection timeout"));

        // Act
        BulkTransactionResponse response = bulkTransactionService.processBulkTransaction(request);

        // Assert
        assertEquals(1, response.getResults().size());
        assertEquals("FAILED", response.getResults().getFirst().getStatus());
        assertTrue(response.getResults().getFirst().getReason().contains("Connection timeout"));
    }




}
