package com.bankgrade.banking.service;

import com.bankgrade.banking.domain.AuditLog;
import com.bankgrade.banking.dto.BankingDtos.AuditResponse;
import com.bankgrade.banking.repository.AuditLogRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {
    private final AuditLogRepository auditLogs;

    public AuditService(AuditLogRepository auditLogs) {
        this.auditLogs = auditLogs;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(String actorEmail, String action, String details) {
        auditLogs.save(new AuditLog(actorEmail, action, details));
    }

    @Transactional(readOnly = true)
    public List<AuditResponse> recent() {
        return auditLogs.findTop100ByOrderByCreatedAtDesc().stream()
                .map(log -> new AuditResponse(log.getId(), log.getActorEmail(), log.getAction(), log.getDetails(),
                        log.getCreatedAt()))
                .toList();
    }
}
