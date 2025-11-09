package dev.emeka.bulktransactionservice.payload.request;

import dev.emeka.bulktransactionservice.payload.dto.TransactionsDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class BulkTransactionRequest {
    @NotBlank(message = "Batch ID is required")
    private String batchId;
    @NotEmpty(message = "Transactions list cannot be empty")
    @Valid
    private List<TransactionsDTO> transactions;
}
