package dev.emeka.bulktransactionservice.controller;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {
    
    private final MeterRegistry meterRegistry;

    @GetMapping("/metrics")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Map<String, Object> getMetrics() {
        log.info("👤 Admin accessing metrics");
        
        Map<String, Object> metrics = new HashMap<>();
        
        Counter successCounter = meterRegistry.find("bulk.transactions.success").counter();
        Counter failedCounter = meterRegistry.find("bulk.transactions.failed").counter();
        
        double successCount = successCounter != null ? successCounter.count() : 0.0;
        double failedCount = failedCounter != null ? failedCounter.count() : 0.0;
        
        metrics.put("successfulTransactions", successCount);
        metrics.put("failedTransactions", failedCount);
        metrics.put("totalTransactions", successCount + failedCount);
        
        log.info("📊 Metrics retrieved - Success: {}, Failed: {}", successCount, failedCount);
        
        return metrics;
    }
}