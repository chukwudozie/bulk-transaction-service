package dev.emeka.bulktransactionservice.payload.response;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
public class TransactionServiceResponse {
    private String transactionId;
    private boolean success;
    private String message;
}