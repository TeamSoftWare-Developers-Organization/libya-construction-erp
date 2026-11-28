package com.erp.domain.contracts;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Entity
@DiscriminatorValue("OWNER")
public class OwnerContract extends AbstractContract {

    protected OwnerContract() {
    }

    public OwnerContract(UUID projectId, String contractNumber, String partyName, String currency,
                         BigDecimal exchangeRateToLyd, BigDecimal totalValue,
                         BigDecimal retentionPercentage, BigDecimal advancePaymentPercentage) {
        super(projectId, contractNumber, partyName, currency, exchangeRateToLyd, totalValue,
                retentionPercentage, advancePaymentPercentage);
    }

    @Override
    public BigDecimal calculateRetentionAmount(BigDecimal grossAmount) {
        // Standard owner contract retention on certified work value
        return grossAmount.multiply(getRetentionPercentage())
                .divide(BigDecimal.valueOf(100), 3, RoundingMode.HALF_UP);
    }
}
