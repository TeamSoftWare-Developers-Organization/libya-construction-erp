package com.erp.domain.accounting;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "chart_of_accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Account parent;

    @Column(unique = true, nullable = false, length = 50)
    private String code; // مثال: 1 -> 11 -> 1101 -> 1101001

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int level; // 1 إلى 4

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AccountType type; // ASSET, LIABILITY, EQUITY, REVENUE, EXPENSE

    protected Account() {
    }

    public Account(Account parent, String code, String name, int level, AccountType type) {
        this.parent = parent;
        this.code = code;
        this.name = name;
        this.level = level;
        this.type = type;
        validateHierarchy();
    }

    @PrePersist
    @PreUpdate
    public void validateHierarchy() {
        if (this.level < 1 || this.level > 4) {
            throw new IllegalStateException("دليل الحسابات يدعم من المستوى 1 إلى المستوى 4 فقط.");
        }
        if (this.level == 1 && this.parent != null) {
            throw new IllegalStateException("حساب المستوى الأول لا يمكن أن يكون له حساب أب.");
        }
        if (this.level > 1 && (this.parent == null || this.parent.getLevel() != this.level - 1)) {
            throw new IllegalStateException("يجب ربط الحساب الفرعي بحساب أب من المستوى السابق مباشرة.");
        }
    }

    public UUID getId() { return id; }
    public Account getParent() { return parent; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public int getLevel() { return level; }
    public AccountType getType() { return type; }
}
