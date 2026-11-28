package com.erp.domain.accounting;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "journal_entries")
public class JournalEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "project_id")
    private UUID projectId;

    @Column(name = "reference_no", nullable = false, unique = true, length = 100)
    private String referenceNo;

    @Column(name = "entry_date", nullable = false)
    private LocalDate entryDate;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false)
    private boolean automated;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @OneToMany(mappedBy = "journalEntry", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JournalLine> lines = new ArrayList<>();

    protected JournalEntry() {
    }

    public JournalEntry(UUID projectId, LocalDate entryDate, String description, boolean automated) {
        this(projectId, "JE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(), entryDate, description, automated);
    }

    public JournalEntry(UUID projectId, String referenceNo, LocalDate entryDate, String description, boolean automated) {
        this.projectId = projectId;
        this.referenceNo = referenceNo;
        this.entryDate = entryDate;
        this.description = description;
        this.automated = automated;
        this.createdAt = OffsetDateTime.now();
    }

    public void addLine(JournalLine line) {
        line.assignJournalEntry(this);
        this.lines.add(line);
    }

    public void validateBalance() {
        if (lines.isEmpty()) {
            throw new IllegalStateException("لا يمكن حفظ قيد محاسبي بدون بنود.");
        }
        BigDecimal totalDebitLyd = lines.stream()
                .map(JournalLine::getDebitLyd)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCreditLyd = lines.stream()
                .map(JournalLine::getCreditLyd)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalDebitLyd.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("يجب أن تكون قيمة القيد المحاسبي أكبر من صفر.");
        }
        if (totalDebitLyd.compareTo(totalCreditLyd) != 0) {
            throw new IllegalStateException(
                    "القيد المحاسبي غير متوازن: إجمالي المدين (" + totalDebitLyd + ") لا يساوي إجمالي الدائن (" + totalCreditLyd + ")."
            );
        }
    }

    public BigDecimal getTotalAmountLyd() {
        return lines.stream()
                .map(JournalLine::getDebitLyd)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public UUID getId() { return id; }
    public UUID getProjectId() { return projectId; }
    public String getReferenceNo() { return referenceNo; }
    public LocalDate getEntryDate() { return entryDate; }
    public String getDescription() { return description; }
    public boolean isAutomated() { return automated; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public List<JournalLine> getLines() { return Collections.unmodifiableList(lines); }
}
