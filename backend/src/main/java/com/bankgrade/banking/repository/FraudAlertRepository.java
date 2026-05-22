package com.bankgrade.banking.repository;

import com.bankgrade.banking.domain.FraudAlert;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FraudAlertRepository extends JpaRepository<FraudAlert, UUID> {
    List<FraudAlert> findByResolvedFalseOrderByCreatedAtDesc();
}
