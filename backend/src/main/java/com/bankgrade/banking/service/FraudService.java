package com.bankgrade.banking.service;

import com.bankgrade.banking.domain.FraudAlert;
import com.bankgrade.banking.domain.FraudDecision;
import com.bankgrade.banking.dto.BankingDtos.FraudAlertResponse;
import com.bankgrade.banking.exception.ApiException;
import com.bankgrade.banking.repository.FraudAlertRepository;
import com.bankgrade.banking.repository.LedgerTransactionRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FraudService {
    private static final BigDecimal REVIEW_LIMIT = new BigDecimal("15000.00");
    private static final BigDecimal BLOCK_LIMIT = new BigDecimal("50000.00");

    private final FraudAlertRepository fraudAlerts;
    private final LedgerTransactionRepository transactions;

    public FraudService(FraudAlertRepository fraudAlerts, LedgerTransactionRepository transactions) {
        this.fraudAlerts = fraudAlerts;
        this.transactions = transactions;
    }

    public FraudDecision evaluate(UUID sourceAccountId, BigDecimal amount) {
        long recentTransfers = transactions.countBySourceAccount_IdAndCreatedAtAfter(
                sourceAccountId,
                Instant.now().minus(5, ChronoUnit.MINUTES));

        if (amount.compareTo(BLOCK_LIMIT) > 0) {
            fraudAlerts.save(new FraudAlert(sourceAccountId, amount, FraudDecision.BLOCKED, "Amount exceeds hard limit"));
            return FraudDecision.BLOCKED;
        }
        if (amount.compareTo(REVIEW_LIMIT) > 0 || recentTransfers >= 3) {
            fraudAlerts.save(new FraudAlert(sourceAccountId, amount, FraudDecision.REVIEW,
                    "High-value or high-frequency transfer"));
            return FraudDecision.REVIEW;
        }
        return FraudDecision.APPROVED;
    }

    @Transactional(readOnly = true)
    public List<FraudAlertResponse> openAlerts() {
        return fraudAlerts.findByResolvedFalseOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public void resolve(UUID id) {
        FraudAlert alert = fraudAlerts.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Fraud alert not found"));
        alert.resolve();
    }

    private FraudAlertResponse toResponse(FraudAlert alert) {
        return new FraudAlertResponse(alert.getId(), alert.getSourceAccountId(), alert.getAmount(),
                alert.getDecision(), alert.getReason(), alert.isResolved(), alert.getCreatedAt());
    }
}
