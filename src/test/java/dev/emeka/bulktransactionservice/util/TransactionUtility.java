package dev.emeka.bulktransactionservice.util;

import dev.emeka.bulktransactionservice.payload.dto.TransactionsDTO;
import dev.emeka.bulktransactionservice.payload.request.BulkTransactionRequest;

import java.math.BigDecimal;
import java.util.Arrays;

public class TransactionUtility {
    public static BulkTransactionRequest createRequest(String batchId, TransactionsDTO... transactions) {
        BulkTransactionRequest request = new BulkTransactionRequest();
        request.setBatchId(batchId);
        request.setTransactions(Arrays.asList(transactions));
        return request;
    }

    public static TransactionsDTO createTransaction(String id, String from, String to, String amount) {
        TransactionsDTO dto = new TransactionsDTO();
        dto.setTransactionId(id);
        dto.setFromAccount(from);
        dto.setToAccount(to);
        dto.setAmount(new BigDecimal(amount));
        return dto;
    }
}
