package dev.emeka.bulktransactionservice.payload.dto;

import lombok.*;

@Getter
@Setter
@Builder
@ToString
@AllArgsConstructor
public class TransactionResponseDTO {
    private String transactionId;
    private String status;
    private String reason;

    public static TransactionResponseDTO success(String transactionId) {
        return TransactionResponseDTO.builder()
                .transactionId(transactionId)
                .status("SUCCESS")
                .build();
    }

    public static TransactionResponseDTO failure(String transactionId, String reason) {
        return TransactionResponseDTO.builder()
                .transactionId(transactionId)
                .status("FAILED")
                .reason(reason)
                .build();
    }

}
