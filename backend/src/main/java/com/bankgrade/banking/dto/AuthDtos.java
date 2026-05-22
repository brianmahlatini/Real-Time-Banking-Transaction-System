package com.bankgrade.banking.dto;

import com.bankgrade.banking.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public final class AuthDtos {
    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank String fullName,
            @Email @NotBlank String email,
            @Size(min = 8) String password,
            Role requestedRole) {
    }

    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password,
            @NotNull Role loginAs) {
    }

    public record AuthResponse(
            String token,
            UUID userId,
            String fullName,
            String email,
            Role role) {
    }
}
