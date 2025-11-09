package dev.emeka.bulktransactionservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.emeka.bulktransactionservice.payload.request.BulkTransactionRequest;
import dev.emeka.bulktransactionservice.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static dev.emeka.bulktransactionservice.util.TransactionUtility.createRequest;
import static dev.emeka.bulktransactionservice.util.TransactionUtility.createTransaction;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class BulkControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    void testProcessBulkTransaction_Unauthorized() throws Exception {
        BulkTransactionRequest request = createRequest("BATCH001",
                createTransaction("TX001", "100", "200", "100.00"));

        mockMvc.perform(post("/api/v1/bulk-transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
    @Test
    void testProcessBulkTransaction_WithUserRole_Success() throws Exception {
        // Generate token with ROLE_USER
        String token = jwtUtil.generateToken("testuser", List.of("ROLE_USER"));

        BulkTransactionRequest request = createRequest("BATCH002",
                createTransaction("TX001", "100", "200", "100.00"));

        mockMvc.perform(post("/api/v1/bulk-transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.batchId").value("BATCH002"))
                .andExpect(jsonPath("$.results").isArray());
    }
    @Test
    void testProcessBulkTransaction_ValidationError_EmptyBatchId() throws Exception {
        String token = jwtUtil.generateToken("testuser", Arrays.asList("ROLE_USER"));

        BulkTransactionRequest request = createRequest("", // Empty batch ID
                createTransaction("TX001", "100", "200", "100.00"));

        mockMvc.perform(post("/api/v1/bulk-transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void testAdminMetrics_WithAdminRole_Success() throws Exception {
        String token = jwtUtil.generateToken("admin",
                Arrays.asList("ROLE_ADMIN", "ROLE_USER"));

        mockMvc.perform(get("/api/v1/admin/metrics")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successfulTransactions").exists())
                .andExpect(jsonPath("$.failedTransactions").exists());
    }

    @Test
    void testAdminMetrics_WithUserRole_Forbidden() throws Exception {
        String token = jwtUtil.generateToken("user", List.of("ROLE_USER"));

        mockMvc.perform(get("/api/v1/admin/metrics")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }
}
