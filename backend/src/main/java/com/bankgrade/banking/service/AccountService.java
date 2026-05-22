package com.bankgrade.banking.service;

import com.bankgrade.banking.domain.Account;
import com.bankgrade.banking.domain.AppUser;
import com.bankgrade.banking.dto.BankingDtos.AccountResponse;
import com.bankgrade.banking.dto.BankingDtos.CreateAccountRequest;
import com.bankgrade.banking.exception.ApiException;
import com.bankgrade.banking.repository.AccountRepository;
import com.bankgrade.banking.repository.UserRepository;
import java.security.SecureRandom;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {
    private final AccountRepository accounts;
    private final UserRepository users;
    private final AuditService auditService;
    private final SecureRandom secureRandom = new SecureRandom();

    public AccountService(AccountRepository accounts, UserRepository users, AuditService auditService) {
        this.accounts = accounts;
        this.users = users;
        this.auditService = auditService;
    }

    @Transactional
    public AccountResponse create(String actorEmail, CreateAccountRequest request) {
        AppUser owner = users.findByEmail(request.ownerEmail().toLowerCase())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Owner user not found"));
        Account account = accounts.save(new Account(generateAccountNumber(), owner, request.openingBalance()));
        auditService.record(actorEmail, "ACCOUNT_CREATED", "Created account " + account.getAccountNumber());
        return toResponse(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> mine(String email) {
        return accounts.findByOwner_EmailOrderByCreatedAtDesc(email).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> all() {
        return accounts.findAll().stream().map(this::toResponse).toList();
    }

    private String generateAccountNumber() {
        String accountNumber;
        do {
            accountNumber = "62" + secureRandom.nextInt(100_000_000, 999_999_999);
        } while (accounts.findByAccountNumber(accountNumber).isPresent());
        return accountNumber;
    }

    private AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getOwner().getEmail(),
                account.getBalance(),
                account.getStatus(),
                account.getCreatedAt());
    }
}
