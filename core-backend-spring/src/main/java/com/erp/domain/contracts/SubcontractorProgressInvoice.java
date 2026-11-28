package com.erp.domain.contracts;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("SUBCONTRACTOR_PROGRESS")
public class SubcontractorProgressInvoice extends AbstractInvoice {

    protected SubcontractorProgressInvoice() {
    }

    public SubcontractorProgressInvoice(SubcontractorContract contract, String invoiceNumber, LocalDate invoiceDate, BigDecimal grossAmount) {
        super(contract, invoiceNumber, invoiceDate, grossAmount);
    }

    @Override
    public String getInvoiceDirection() {
        return "PAYABLE";
    }
}
