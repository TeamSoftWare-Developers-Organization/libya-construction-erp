package com.erp.patterns.decorator;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class InvoiceCalculatorTest {

    @Test
    void calculatesNetPayableWithRetentionAndAdvanceDeductions() {
        BigDecimal gross = new BigDecimal("100000.000");
        InvoiceCalculator calculator = new AdvancePaymentDeduction(
                new RetentionDeduction(new BaseInvoiceCalculator(gross), gross, new BigDecimal("5.0")),
                gross,
                new BigDecimal("10.0")
        );

        assertThat(calculator.calculateNetPayable()).isEqualByComparingTo("85000.000");
        assertThat(calculator.getBreakdown())
                .contains("100000.000")
                .contains("5.0%")
                .contains("10.0%");
    }

    @Test
    void chainsTaxStampDeductionCleanly() {
        BigDecimal gross = new BigDecimal("200000.000");
        InvoiceCalculator calculator = new TaxStampDeduction(
                new RetentionDeduction(new BaseInvoiceCalculator(gross), gross, new BigDecimal("5.0")),
                gross,
                new BigDecimal("0.5")
        );

        assertThat(calculator.calculateNetPayable()).isEqualByComparingTo("189000.000");
    }
}
