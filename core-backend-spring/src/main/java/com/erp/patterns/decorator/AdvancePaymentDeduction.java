package com.erp.patterns.decorator;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Deducts advance payment recovery (استرداد الدفعة المقدمة).
 */
public class AdvancePaymentDeduction extends DeductionDecorator {

    private final BigDecimal grossAmount;
    private final BigDecimal advanceRate;

    public AdvancePaymentDeduction(InvoiceCalculator wrapped, BigDecimal grossAmount, BigDecimal advanceRate) {
        super(wrapped);
        this.grossAmount = grossAmount;
        this.advanceRate = advanceRate;
    }

    public BigDecimal getDeductionAmount() {
        return grossAmount.multiply(advanceRate)
                .divide(BigDecimal.valueOf(100), 3, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateNetPayable() {
        return wrapped.calculateNetPayable().subtract(getDeductionAmount());
    }

    @Override
    public String getBreakdown() {
        return wrapped.getBreakdown() + " | استرداد دفعة مقدمة (" + advanceRate + "%)";
    }
}
