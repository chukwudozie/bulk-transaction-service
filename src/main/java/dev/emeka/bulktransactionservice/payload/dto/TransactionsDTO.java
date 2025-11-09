package dev.emeka.bulktransactionservice.payload.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
@NoArgsConstructor
public class TransactionsDTO {
    @NotBlank(message = "Transaction Id is required for transaction")
    private String transactionId;
    @NotBlank(message = "From account is required")
    private String fromAccount;
    @NotBlank(message = "To account is required")
    private String toAccount;
    @Positive(message = "Amount must be greater than 0")
    private BigDecimal amount;
}
