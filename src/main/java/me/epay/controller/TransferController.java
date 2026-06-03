package me.epay.controller;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.epay.dto.TransferRequest;
import me.epay.model.TransferRecord;
import me.epay.service.TransferService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    @PostMapping
    @CircuitBreaker(name = "transferService", fallbackMethod = "fallbackTransfer")
    public ResponseEntity<?> executeTransfer(
            @RequestHeader("X-Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody TransferRequest request) {
        
        try {
            TransferRecord result = transferService.transferMoney(request, idempotencyKey);
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        } catch (ObjectOptimisticLockingFailureException e) {
            // High concurrency collision occurred
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Transaction collision detected. Please retry your request.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Spring Cloud Circuit Breaker Fallback
    public ResponseEntity<?> fallbackTransfer(String idempotencyKey, TransferRequest request, Throwable t) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Transfer system is currently experiencing high load. Please try again later.");
    }
}