package dev.emeka.bulktransactionservice.payload.response;

import dev.emeka.bulktransactionservice.payload.dto.TransactionResponseDTO;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
@Builder
public class BulkTransactionResponse {
    private String batchId;
    private List<TransactionResponseDTO> results;


}
