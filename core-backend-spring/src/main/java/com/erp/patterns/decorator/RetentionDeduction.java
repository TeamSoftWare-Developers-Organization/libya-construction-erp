package com.erp.patterns.decorator;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Deducts performance guarantee retention (ضمان حسن التنفيذ).
 */
public class RetentionDeduction extends DeductionDecorator {

    private final BigDecimal grossAmount;
    private final BigDecimal retentionRate;

    public RetentionDeduction(InvoiceCalculator wrapped, BigDecimal grossAmount, BigDecimal retentionRate) {
        super(wrapped);
        this.grossAmount = grossAmount;
        this.retentionRate = retentionRate;
    }

    public BigDecimal getDeductionAmount() {
        return grossAmount.multiply(retentionRate)
                .divide(BigDecimal.valueOf(100), 3, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateNetPayable() {
        return wrapped.calculateNetPayable().subtract(getDeductionAmount());
    }

    @Override
    public String getBreakdown() {
        return wrapped.getBreakdown() + " | خصم ضمان حسن تنفيذ (" + retentionRate + "%)";
    }
}
