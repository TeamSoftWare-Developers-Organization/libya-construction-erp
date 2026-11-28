package com.erp.infrastructure.persistence;

import com.erp.domain.contracts.AbstractInvoice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface InvoiceRepository extends JpaRepository<AbstractInvoice, UUID> {
    @EntityGraph(attributePaths = {"contract"})
    Optional<AbstractInvoice> findWithContractById(UUID id);
}
