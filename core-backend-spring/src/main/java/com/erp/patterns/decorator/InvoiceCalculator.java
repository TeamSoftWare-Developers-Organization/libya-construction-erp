package com.erp.patterns.decorator;

import java.math.BigDecimal;

/**
 * Base contract for calculating net payable amounts on progress invoices.
 */
public interface InvoiceCalculator {
    BigDecimal calculateNetPayable();
    String getBreakdown();
}
