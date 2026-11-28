package com.erp.domain.contracts;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("OWNER_PROGRESS")
public class OwnerProgressInvoice extends AbstractInvoice {

    protected OwnerProgressInvoice() {
    }

    public OwnerProgressInvoice(OwnerContract contract, String invoiceNumber, LocalDate invoiceDate, BigDecimal grossAmount) {
        super(contract, invoiceNumber, invoiceDate, grossAmount);
    }

    @Override
    public String getInvoiceDirection() {
        return "RECEIVABLE";
    }
}
