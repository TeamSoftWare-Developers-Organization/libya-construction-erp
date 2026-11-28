package com.erp.domain.contracts;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "invoices")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "invoice_category", discriminatorType = DiscriminatorType.STRING)
public abstract class AbstractInvoice {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id", nullable = false)
    private AbstractContract contract;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "invoice_number", nullable = false, unique = true, length = 100)
    private String invoiceNumber;

    @Column(name = "invoice_date", nullable = false)
    private LocalDate invoiceDate;

    @Column(name = "gross_amount", nullable = false, precision = 19, scale = 3)
    private BigDecimal grossAmount;

    @Column(name = "retention_amount", nullable = false, precision = 19, scale = 3)
    private BigDecimal retentionAmount;

    @Column(name = "advance_deduction_amount", nullable = false, precision = 19, scale = 3)
    private BigDecimal advanceDeductionAmount;

    @Column(name = "tax_deduction_amount", nullable = false, precision = 19, scale = 3)
    private BigDecimal taxDeductionAmount;

    @Column(name = "net_payable_amount", nullable = false, precision = 19, scale = 3)
    private BigDecimal netPayableAmount;

    @Column(nullable = false, length = 10)
    private String currency;

    @Column(name = "exchange_rate_to_lyd", nullable = false, precision = 19, scale = 6)
    private BigDecimal exchangeRateToLyd;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private InvoiceStatus status;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Column(name = "approved_at")
    private OffsetDateTime approvedAt;

    @Column(length = 1000)
    private String breakdown;

    protected AbstractInvoice() {
    }

    protected AbstractInvoice(AbstractContract contract, String invoiceNumber, LocalDate invoiceDate, BigDecimal grossAmount) {
        this.contract = contract;
        this.projectId = contract.getProjectId();
        this.invoiceNumber = invoiceNumber;
        this.invoiceDate = invoiceDate;
        this.grossAmount = grossAmount;
        this.retentionAmount = BigDecimal.ZERO;
        this.advanceDeductionAmount = BigDecimal.ZERO;
        this.taxDeductionAmount = BigDecimal.ZERO;
        this.netPayableAmount = grossAmount;
        this.currency = contract.getCurrency();
        this.exchangeRateToLyd = contract.getExchangeRateToLyd();
        this.status = InvoiceStatus.SUBMITTED;
    }

    public abstract String getInvoiceDirection();

    /**
     * Locks financial amounts upon approval and guards against duplicate approvals.
     */
    public void approve(UUID approvedByUserId,
                        BigDecimal retentionAmount,
                        BigDecimal advanceDeductionAmount,
                        BigDecimal taxDeductionAmount,
                        BigDecimal netPayableAmount,
                        String breakdown) {
        if (this.status == InvoiceStatus.APPROVED) {
            throw new IllegalStateException("تم اعتماد هذا المستخلص مسبقاً ولا يمكن تعديله: " + this.invoiceNumber);
        }
        if (this.status == InvoiceStatus.REJECTED) {
            throw new IllegalStateException("لا يمكن اعتماد مستخلص مرفوض: " + this.invoiceNumber);
        }
        this.retentionAmount = retentionAmount;
        this.advanceDeductionAmount = advanceDeductionAmount;
        this.taxDeductionAmount = taxDeductionAmount;
        this.netPayableAmount = netPayableAmount;
        this.breakdown = breakdown;
        this.approvedBy = approvedByUserId;
        this.approvedAt = OffsetDateTime.now();
        this.status = InvoiceStatus.APPROVED;
    }

    public UUID getId() { return id; }
    public AbstractContract getContract() { return contract; }
    public UUID getProjectId() { return projectId; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public LocalDate getInvoiceDate() { return invoiceDate; }
    public BigDecimal getGrossAmount() { return grossAmount; }
    public BigDecimal getRetentionAmount() { return retentionAmount; }
    public BigDecimal getAdvanceDeductionAmount() { return advanceDeductionAmount; }
    public BigDecimal getTaxDeductionAmount() { return taxDeductionAmount; }
    public BigDecimal getNetPayableAmount() { return netPayableAmount; }
    public String getCurrency() { return currency; }
    public BigDecimal getExchangeRateToLyd() { return exchangeRateToLyd; }
    public InvoiceStatus getStatus() { return status; }
    public UUID getApprovedBy() { return approvedBy; }
    public OffsetDateTime getApprovedAt() { return approvedAt; }
    public String getBreakdown() { return breakdown; }
}
