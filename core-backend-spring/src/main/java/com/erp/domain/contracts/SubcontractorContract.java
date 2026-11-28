package com.erp.domain.contracts;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Entity
@DiscriminatorValue("SUBCONTRACTOR")
public class SubcontractorContract extends AbstractContract {

    private static final BigDecimal DEFAULT_SUBCONTRACTOR_CAP_PCT = new BigDecimal("10.00");

    protected SubcontractorContract() {
    }

    public SubcontractorContract(UUID projectId, String contractNumber, String partyName, String currency,
                                 BigDecimal exchangeRateToLyd, BigDecimal totalValue,
                                 BigDecimal retentionPercentage, BigDecimal advancePaymentPercentage) {
        super(projectId, contractNumber, partyName, currency, exchangeRateToLyd, totalValue,
                retentionPercentage, advancePaymentPercentage);
    }

    @Override
    public BigDecimal calculateRetentionAmount(BigDecimal grossAmount) {
        // Subcontractor retention enforces minimum contractual guarantee up to 10% cap
        BigDecimal effectiveRate = getRetentionPercentage().min(DEFAULT_SUBCONTRACTOR_CAP_PCT);
        return grossAmount.multiply(effectiveRate)
                .divide(BigDecimal.valueOf(100), 3, RoundingMode.HALF_UP);
    }
}
