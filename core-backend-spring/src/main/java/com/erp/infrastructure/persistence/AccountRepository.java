package com.erp.infrastructure.persistence;

import com.erp.domain.accounting.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID> {
    Optional<Account> findByCode(String code);

    @Query("SELECT a FROM Account a LEFT JOIN FETCH a.parent ORDER BY a.code ASC")
    List<Account> findAllWithParentOrderByCode();

    @Query("SELECT a FROM Account a LEFT JOIN FETCH a.parent WHERE a.level = :level ORDER BY a.code ASC")
    List<Account> findByLevelWithParentOrderByCode(int level);
}
