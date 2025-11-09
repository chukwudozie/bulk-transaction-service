package dev.emeka.bulktransactionservice.service;

import dev.emeka.bulktransactionservice.payload.request.BulkTransactionRequest;
import dev.emeka.bulktransactionservice.payload.response.BulkTransactionResponse;
import jakarta.validation.Valid;

public interface BulkTransactionService {
    BulkTransactionResponse processBulkTransaction(BulkTransactionRequest request);

}
