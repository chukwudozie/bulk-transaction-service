package dev.emeka.bulktransactionservice.service.impl;

import dev.emeka.bulktransactionservice.exceptions.custom.ApiException;
import dev.emeka.bulktransactionservice.payload.request.TokenRequest;
import dev.emeka.bulktransactionservice.security.JwtUtil;
import dev.emeka.bulktransactionservice.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final JwtUtil jwtUtil;
    @Override
    public Map<String, String> generateToken(TokenRequest request) {
        log.info("📝 Token request for user: {} with role: {}", request.getUsername(), request.getRole());

        List<String> roles;
        if ("admin".equalsIgnoreCase(request.getRole())) {
            roles = Arrays.asList("ROLE_ADMIN", "ROLE_USER");
            log.info("✓ Admin token - granting ROLE_ADMIN and ROLE_USER");
        } else  if ("user".equalsIgnoreCase(request.getRole())) {
            roles = List.of("ROLE_USER");
            log.info("✓ User token - granting ROLE_USER");
        }else{
            throw new ApiException("Invalid role : "+request.getUsername(), 401);
        }

        String token = jwtUtil.generateToken(request.getUsername(), roles);

        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        response.put("type", "Bearer");
        response.put("username", request.getUsername());
        response.put("roles", String.join(", ", roles));

        log.info("✅ Token generated successfully for: {}", request.getUsername());
        return response;
    }
}
