package com.bankgrade.banking.service;

import com.bankgrade.banking.dto.BankingDtos.UserResponse;
import com.bankgrade.banking.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {
    private final UserRepository users;

    public AdminService(UserRepository users) {
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> users() {
        return users.findAll().stream()
                .map(user -> new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole(),
                        user.isEnabled(), user.getCreatedAt()))
                .toList();
    }
}
