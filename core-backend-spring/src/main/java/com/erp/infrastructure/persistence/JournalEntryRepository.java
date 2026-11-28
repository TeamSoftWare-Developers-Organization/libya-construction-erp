package com.erp.infrastructure.persistence;

import com.erp.domain.accounting.AccountType;
import com.erp.domain.accounting.JournalEntry;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface JournalEntryRepository extends JpaRepository<JournalEntry, UUID> {

    @EntityGraph(attributePaths = {"lines"})
    List<JournalEntry> findByProjectIdOrderByEntryDateDesc(UUID projectId);

    @EntityGraph(attributePaths = {"lines"})
    List<JournalEntry> findAllByOrderByEntryDateDesc();

    @Query("""
            SELECT COALESCE(SUM(l.creditLyd - l.debitLyd), 0)
            FROM JournalLine l
            WHERE l.journalEntry.projectId = :projectId
              AND l.account.type = :accountType
            """)
    BigDecimal sumCreditMinusDebitLydByProjectAndType(@Param("projectId") UUID projectId,
                                                      @Param("accountType") AccountType accountType);

    @Query("""
            SELECT COALESCE(SUM(l.debitLyd - l.creditLyd), 0)
            FROM JournalLine l
            WHERE l.journalEntry.projectId = :projectId
              AND l.account.type = :accountType
            """)
    BigDecimal sumDebitMinusCreditLydByProjectAndType(@Param("projectId") UUID projectId,
                                                      @Param("accountType") AccountType accountType);
}
