package dev.emeka.bulktransactionservice.controller;

import dev.emeka.bulktransactionservice.payload.response.BulkTransactionResponse;
import dev.emeka.bulktransactionservice.payload.request.BulkTransactionRequest;
import dev.emeka.bulktransactionservice.service.BulkTransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1")
@RequiredArgsConstructor
public class BulkTransactionsController {

    private final BulkTransactionService bulkTransactionService;


    @PostMapping("/bulk-transactions")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<BulkTransactionResponse> processBulkTransaction(@RequestBody @Valid BulkTransactionRequest request) {
        return ResponseEntity.ok(bulkTransactionService.processBulkTransaction(request));

    }
}
