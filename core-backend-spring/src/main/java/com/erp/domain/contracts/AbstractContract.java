package com.erp.domain.contracts;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "contracts")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "contract_category", discriminatorType = DiscriminatorType.STRING)
public abstract class AbstractContract {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "contract_number", nullable = false, unique = true, length = 100)
    private String contractNumber;

    @Column(name = "party_name", nullable = false)
    private String partyName;

    @Column(nullable = false, length = 10)
    private String currency; // LYD, USD, EUR

    @Column(name = "exchange_rate_to_lyd", nullable = false, precision = 19, scale = 6)
    private BigDecimal exchangeRateToLyd;

    @Column(name = "total_value", nullable = false, precision = 19, scale = 3)
    private BigDecimal totalValue;

    @Column(name = "retention_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal retentionPercentage;

    @Column(name = "advance_payment_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal advancePaymentPercentage;

    protected AbstractContract() {
    }

    protected AbstractContract(UUID projectId, String contractNumber, String partyName, String currency,
                               BigDecimal exchangeRateToLyd, BigDecimal totalValue,
                               BigDecimal retentionPercentage, BigDecimal advancePaymentPercentage) {
        this.projectId = projectId;
        this.contractNumber = contractNumber;
        this.partyName = partyName;
        this.currency = currency;
        this.exchangeRateToLyd = exchangeRateToLyd;
        this.totalValue = totalValue;
        this.retentionPercentage = retentionPercentage;
        this.advancePaymentPercentage = advancePaymentPercentage;
    }

    /**
     * Polymorphic retention rule depending on owner vs. subcontractor contract terms.
     */
    public abstract BigDecimal calculateRetentionAmount(BigDecimal grossAmount);

    public UUID getId() { return id; }
    public UUID getProjectId() { return projectId; }
    public String getContractNumber() { return contractNumber; }
    public String getPartyName() { return partyName; }
    public String getCurrency() { return currency; }
    public BigDecimal getExchangeRateToLyd() { return exchangeRateToLyd; }
    public BigDecimal getTotalValue() { return totalValue; }
    public BigDecimal getRetentionPercentage() { return retentionPercentage; }
    public BigDecimal getAdvancePaymentPercentage() { return advancePaymentPercentage; }
}
