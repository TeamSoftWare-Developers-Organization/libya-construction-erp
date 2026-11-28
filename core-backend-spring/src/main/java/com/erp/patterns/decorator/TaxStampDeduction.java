package com.erp.patterns.decorator;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Deducts Libyan stamp/withholding tax percentage (ضريبة الدمغة / الاستقطاع).
 */
public class TaxStampDeduction extends DeductionDecorator {

    private final BigDecimal grossAmount;
    private final BigDecimal taxRate;

    public TaxStampDeduction(InvoiceCalculator wrapped, BigDecimal grossAmount, BigDecimal taxRate) {
        super(wrapped);
        this.grossAmount = grossAmount;
        this.taxRate = taxRate;
    }

    public BigDecimal getDeductionAmount() {
        return grossAmount.multiply(taxRate)
                .divide(BigDecimal.valueOf(100), 3, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateNetPayable() {
        return wrapped.calculateNetPayable().subtract(getDeductionAmount());
    }

    @Override
    public String getBreakdown() {
        return wrapped.getBreakdown() + " | ضريبة دمغة واستقطاع (" + taxRate + "%)";
    }
}
