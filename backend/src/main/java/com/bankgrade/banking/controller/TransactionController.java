package com.bankgrade.banking.controller;

import com.bankgrade.banking.dto.BankingDtos.TransactionResponse;
import com.bankgrade.banking.dto.BankingDtos.TransferRequest;
import com.bankgrade.banking.service.TransactionService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/me")
    List<TransactionResponse> mine(Principal principal) {
        return transactionService.mine(principal.getName());
    }

    @PostMapping("/transfer")
    TransactionResponse transfer(Principal principal, @Valid @RequestBody TransferRequest request) {
        return transactionService.transfer(principal.getName(), request);
    }
}
