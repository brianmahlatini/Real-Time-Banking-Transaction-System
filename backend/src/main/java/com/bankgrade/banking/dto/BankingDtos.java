package com.bankgrade.banking.dto;

import com.bankgrade.banking.domain.AccountStatus;
import com.bankgrade.banking.domain.FraudDecision;
import com.bankgrade.banking.domain.Role;
import com.bankgrade.banking.domain.TransactionStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class BankingDtos {
    private BankingDtos() {
    }

    public record AccountResponse(
            UUID id,
            String accountNumber,
            String ownerEmail,
            BigDecimal balance,
            AccountStatus status,
            Instant createdAt) {
    }

    public record CreateAccountRequest(
            @NotBlank String ownerEmail,
            @NotNull @DecimalMin("0.00") BigDecimal openingBalance) {
    }

    public record TransferRequest(
            @NotNull UUID sourceAccountId,
            @NotNull UUID destinationAccountId,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            @NotBlank String reference) {
    }

    public record TransactionResponse(
            UUID id,
            String sourceAccountNumber,
            String destinationAccountNumber,
            BigDecimal amount,
            String currency,
            String reference,
            TransactionStatus status,
            Instant createdAt) {
    }

    public record FraudAlertResponse(
            UUID id,
            UUID sourceAccountId,
            BigDecimal amount,
            FraudDecision decision,
            String reason,
            boolean resolved,
            Instant createdAt) {
    }

    public record UserResponse(UUID id, String fullName, String email, Role role, boolean enabled, Instant createdAt) {
    }

    public record AuditResponse(UUID id, String actorEmail, String action, String details, Instant createdAt) {
    }
}
