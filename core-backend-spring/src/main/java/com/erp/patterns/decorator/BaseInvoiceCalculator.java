package com.erp.patterns.decorator;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Base component representing the certified gross amount before deductions.
 */
public class BaseInvoiceCalculator implements InvoiceCalculator {

    private final BigDecimal grossAmount;

    public BaseInvoiceCalculator(BigDecimal grossAmount) {
        if (grossAmount == null || grossAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("المبلغ الإجمالي للأعمال المنفذة يجب أن يكون موجباً.");
        }
        this.grossAmount = grossAmount.setScale(3, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateNetPayable() {
        return grossAmount;
    }

    @Override
    public String getBreakdown() {
        return "إجمالي الأعمال المنفذة: " + grossAmount;
    }
}
