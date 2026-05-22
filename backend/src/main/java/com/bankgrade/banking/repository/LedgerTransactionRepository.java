package com.bankgrade.banking.repository;

import com.bankgrade.banking.domain.LedgerTransaction;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LedgerTransactionRepository extends JpaRepository<LedgerTransaction, UUID> {
    @Query("""
            select t from LedgerTransaction t
            where t.sourceAccount.owner.email = :email or t.destinationAccount.owner.email = :email
            order by t.createdAt desc
            """)
    List<LedgerTransaction> findLedgerForUser(@Param("email") String email);

    long countBySourceAccount_IdAndCreatedAtAfter(UUID sourceAccountId, Instant since);
}
