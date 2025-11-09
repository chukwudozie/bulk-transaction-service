package dev.emeka.bulktransactionservice.payload.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TransactionServiceRequest {
    private String transactionId;
    private String fromAccount;
    private String toAccount;
    private BigDecimal amount;
}