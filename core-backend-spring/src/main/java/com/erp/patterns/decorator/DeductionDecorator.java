package com.erp.patterns.decorator;

/**
 * Abstract decorator for chaining invoice deductions and taxes cleanly.
 */
public abstract class DeductionDecorator implements InvoiceCalculator {

    protected final InvoiceCalculator wrapped;

    protected DeductionDecorator(InvoiceCalculator wrapped) {
        this.wrapped = wrapped;
    }
}
