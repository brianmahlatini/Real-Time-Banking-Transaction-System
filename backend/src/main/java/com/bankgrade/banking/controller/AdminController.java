package com.bankgrade.banking.controller;

import com.bankgrade.banking.dto.BankingDtos.AccountResponse;
import com.bankgrade.banking.dto.BankingDtos.AuditResponse;
import com.bankgrade.banking.dto.BankingDtos.FraudAlertResponse;
import com.bankgrade.banking.dto.BankingDtos.TransactionResponse;
import com.bankgrade.banking.dto.BankingDtos.UserResponse;
import com.bankgrade.banking.service.AccountService;
import com.bankgrade.banking.service.AdminService;
import com.bankgrade.banking.service.AuditService;
import com.bankgrade.banking.service.FraudService;
import com.bankgrade.banking.service.TransactionService;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService adminService;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final FraudService fraudService;
    private final AuditService auditService;

    public AdminController(AdminService adminService, AccountService accountService,
            TransactionService transactionService, FraudService fraudService, AuditService auditService) {
        this.adminService = adminService;
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.fraudService = fraudService;
        this.auditService = auditService;
    }

    @GetMapping("/users")
    List<UserResponse> users() {
        return adminService.users();
    }

    @GetMapping("/accounts")
    List<AccountResponse> accounts() {
        return accountService.all();
    }

    @GetMapping("/transactions")
    List<TransactionResponse> transactions() {
        return transactionService.all();
    }

    @GetMapping("/fraud-alerts")
    List<FraudAlertResponse> fraudAlerts() {
        return fraudService.openAlerts();
    }

    @PatchMapping("/fraud-alerts/{id}/resolve")
    void resolveFraudAlert(@PathVariable UUID id) {
        fraudService.resolve(id);
    }

    @GetMapping("/audit-logs")
    List<AuditResponse> auditLogs() {
        return auditService.recent();
    }
}
