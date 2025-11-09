package dev.emeka.bulktransactionservice.payload.request;

import lombok.*;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class TokenRequest {
    private String username;
    private String role;
}