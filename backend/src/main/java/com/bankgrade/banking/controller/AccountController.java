package com.bankgrade.banking.controller;

import com.bankgrade.banking.dto.BankingDtos.AccountResponse;
import com.bankgrade.banking.dto.BankingDtos.CreateAccountRequest;
import com.bankgrade.banking.service.AccountService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/me")
    List<AccountResponse> mine(Principal principal) {
        return accountService.mine(principal.getName());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    AccountResponse create(Principal principal, @Valid @RequestBody CreateAccountRequest request) {
        return accountService.create(principal.getName(), request);
    }
}
