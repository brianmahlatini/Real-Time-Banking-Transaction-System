package com.bankgrade.banking.service;

import com.bankgrade.banking.domain.AppUser;
import com.bankgrade.banking.domain.Role;
import com.bankgrade.banking.dto.AuthDtos.AuthResponse;
import com.bankgrade.banking.dto.AuthDtos.LoginRequest;
import com.bankgrade.banking.dto.AuthDtos.RegisterRequest;
import com.bankgrade.banking.exception.ApiException;
import com.bankgrade.banking.repository.UserRepository;
import com.bankgrade.banking.security.JwtService;
import java.time.Duration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final StringRedisTemplate redis;
    private final AuditService auditService;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService,
            StringRedisTemplate redis, AuditService auditService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.redis = redis;
        this.auditService = auditService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        }

        Role role = users.count() == 0 ? Role.ADMIN : Role.USER;
        AppUser user = users.save(new AppUser(
                request.fullName(),
                email,
                passwordEncoder.encode(request.password()),
                role));
        auditService.record(email, "USER_REGISTERED", "Created user with role " + role);
        return issue(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        AppUser user = users.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        if (!user.isEnabled() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        if (user.getRole() != request.loginAs()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Selected login role does not match this account");
        }
        auditService.record(user.getEmail(), "USER_LOGIN", "Authenticated as " + user.getRole());
        return issue(user);
    }

    private AuthResponse issue(AppUser user) {
        String token = jwtService.issue(user);
        redis.opsForValue().set("session:" + user.getEmail(), "active", Duration.ofMinutes(90));
        return new AuthResponse(token, user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }
}
