package com.erp.infrastructure.persistence;

import com.erp.domain.contracts.AbstractContract;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ContractRepository extends JpaRepository<AbstractContract, UUID> {
    List<AbstractContract> findByProjectId(UUID projectId);
}
