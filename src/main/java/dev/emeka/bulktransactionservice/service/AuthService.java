package dev.emeka.bulktransactionservice.service;

import dev.emeka.bulktransactionservice.payload.request.TokenRequest;

import java.util.Map;

public interface AuthService {
    Map<String, String> generateToken(TokenRequest request);
}
