package com.bankgrade.banking.service;

import com.bankgrade.banking.domain.Account;
import com.bankgrade.banking.domain.AccountStatus;
import com.bankgrade.banking.domain.FraudDecision;
import com.bankgrade.banking.domain.LedgerTransaction;
import com.bankgrade.banking.domain.TransactionStatus;
import com.bankgrade.banking.dto.BankingDtos.TransactionResponse;
import com.bankgrade.banking.dto.BankingDtos.TransferRequest;
import com.bankgrade.banking.exception.ApiException;
import com.bankgrade.banking.repository.AccountRepository;
import com.bankgrade.banking.repository.LedgerTransactionRepository;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {
    private final AccountRepository accounts;
    private final LedgerTransactionRepository transactions;
    private final FraudService fraudService;
    private final TransactionEventPublisher publisher;
    private final AuditService auditService;

    public TransactionService(AccountRepository accounts, LedgerTransactionRepository transactions,
            FraudService fraudService, TransactionEventPublisher publisher, AuditService auditService) {
        this.accounts = accounts;
        this.transactions = transactions;
        this.fraudService = fraudService;
        this.publisher = publisher;
        this.auditService = auditService;
    }

    @Transactional
    public TransactionResponse transfer(String actorEmail, TransferRequest request) {
        if (request.sourceAccountId().equals(request.destinationAccountId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Source and destination accounts must differ");
        }

        List<UUID> orderedIds = List.of(request.sourceAccountId(), request.destinationAccountId()).stream()
                .sorted(Comparator.naturalOrder())
                .toList();
        Account first = lockAccount(orderedIds.get(0));
        Account second = lockAccount(orderedIds.get(1));
        Account source = first.getId().equals(request.sourceAccountId()) ? first : second;
        Account destination = first.getId().equals(request.destinationAccountId()) ? first : second;

        if (!source.getOwner().getEmail().equals(actorEmail)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only transfer from your own account");
        }
        validateTransfer(source, destination, request.amount());

        FraudDecision decision = fraudService.evaluate(source.getId(), request.amount());
        if (decision == FraudDecision.BLOCKED) {
            LedgerTransaction rejected = transactions.save(new LedgerTransaction(
                    source, destination, request.amount(), "ZAR", request.reference(), TransactionStatus.REJECTED));
            auditService.record(actorEmail, "TRANSFER_BLOCKED", "Blocked transfer " + rejected.getId());
            return toResponse(rejected);
        }

        source.debit(request.amount());
        destination.credit(request.amount());
        TransactionStatus status = decision == FraudDecision.REVIEW
                ? TransactionStatus.REVIEW_REQUIRED
                : TransactionStatus.POSTED;
        LedgerTransaction posted = transactions.save(new LedgerTransaction(
                source, destination, request.amount(), "ZAR", request.reference(), status));
        publisher.publish(posted);
        auditService.record(actorEmail, "TRANSFER_POSTED", "Posted transfer " + posted.getId());
        return toResponse(posted);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> mine(String email) {
        return transactions.findLedgerForUser(email).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> all() {
        return transactions.findAll().stream().map(this::toResponse).toList();
    }

    private Account lockAccount(UUID id) {
        return accounts.findByIdForUpdate(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    private void validateTransfer(Account source, Account destination, BigDecimal amount) {
        if (source.getStatus() != AccountStatus.ACTIVE || destination.getStatus() != AccountStatus.ACTIVE) {
            throw new ApiException(HttpStatus.CONFLICT, "Both accounts must be active");
        }
        if (source.getBalance().compareTo(amount) < 0) {
            throw new ApiException(HttpStatus.CONFLICT, "Insufficient funds");
        }
    }

    private TransactionResponse toResponse(LedgerTransaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getSourceAccount().getAccountNumber(),
                transaction.getDestinationAccount().getAccountNumber(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getReference(),
                transaction.getStatus(),
                transaction.getCreatedAt());
    }
}
