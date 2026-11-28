package com.erp.domain.accounting;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "journal_lines")
public class JournalLine {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "journal_entry_id", nullable = false)
    private JournalEntry journalEntry;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(name = "debit_amount", nullable = false, precision = 19, scale = 3)
    private BigDecimal debitAmount;

    @Column(name = "credit_amount", nullable = false, precision = 19, scale = 3)
    private BigDecimal creditAmount;

    @Column(nullable = false, length = 10)
    private String currency;

    @Column(name = "debit_lyd", nullable = false, precision = 19, scale = 3)
    private BigDecimal debitLyd;

    @Column(name = "credit_lyd", nullable = false, precision = 19, scale = 3)
    private BigDecimal creditLyd;

    protected JournalLine() {
    }

    public JournalLine(Account account, BigDecimal debitAmount, BigDecimal creditAmount,
                       String currency, BigDecimal amountLyd) {
        this(
                account,
                debitAmount,
                creditAmount,
                currency,
                debitAmount.compareTo(BigDecimal.ZERO) > 0 ? amountLyd : BigDecimal.ZERO,
                creditAmount.compareTo(BigDecimal.ZERO) > 0 ? amountLyd : BigDecimal.ZERO
        );
    }

    public JournalLine(Account account, BigDecimal debitAmount, BigDecimal creditAmount,
                       String currency, BigDecimal debitLyd, BigDecimal creditLyd) {
        this.account = account;
        this.debitAmount = debitAmount;
        this.creditAmount = creditAmount;
        this.currency = currency;
        this.debitLyd = debitLyd;
        this.creditLyd = creditLyd;
    }

    void assignJournalEntry(JournalEntry journalEntry) {
        this.journalEntry = journalEntry;
    }

    public UUID getId() { return id; }
    public JournalEntry getJournalEntry() { return journalEntry; }
    public Account getAccount() { return account; }
    public BigDecimal getDebitAmount() { return debitAmount; }
    public BigDecimal getCreditAmount() { return creditAmount; }
    public String getCurrency() { return currency; }
    public BigDecimal getDebitLyd() { return debitLyd; }
    public BigDecimal getCreditLyd() { return creditLyd; }
}
