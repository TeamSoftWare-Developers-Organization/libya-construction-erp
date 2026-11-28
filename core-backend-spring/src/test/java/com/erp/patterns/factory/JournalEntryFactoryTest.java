package com.erp.patterns.factory;

import com.erp.domain.accounting.Account;
import com.erp.domain.accounting.AccountType;
import com.erp.domain.accounting.JournalEntry;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JournalEntryFactoryTest {

    private final JournalEntryFactory factory = new JournalEntryFactory();

    @Test
    void createsBalancedMultiCurrencyOwnerInvoiceEntryInLyd() {
        Account assets = new Account(null, "1", "الأصول", 1, AccountType.ASSET);
        Account currentAssets = new Account(assets, "11", "المتداولة", 2, AccountType.ASSET);
        Account clientsCtrl = new Account(currentAssets, "1103", "العملاء", 3, AccountType.ASSET);
        Account clientAcc = new Account(clientsCtrl, "1103001", "عميل", 4, AccountType.ASSET);
        Account retCtrl = new Account(currentAssets, "1104", "ضمان", 3, AccountType.ASSET);
        Account retAcc = new Account(retCtrl, "1104001", "ضمان لدى الغير", 4, AccountType.ASSET);

        Account rev = new Account(null, "4", "الإيرادات", 1, AccountType.REVENUE);
        Account revSub = new Account(rev, "41", "عقود", 2, AccountType.REVENUE);
        Account revCtrl = new Account(revSub, "4101", "مستخلصات", 3, AccountType.REVENUE);
        Account revenueAcc = new Account(revCtrl, "4101001", "إيرادات المشاريع", 4, AccountType.REVENUE);

        JournalEntry entry = factory.createOwnerInvoiceEntry(
                UUID.randomUUID(),
                "INV-USD-01",
                new BigDecimal("10000.000"),
                new BigDecimal("9500.000"),
                new BigDecimal("500.000"),
                "USD",
                new BigDecimal("4.850000"),
                clientAcc,
                retAcc,
                revenueAcc
        );

        assertThat(entry.getLines()).hasSize(3);
        assertThat(entry.getTotalAmountLyd()).isEqualByComparingTo("48500.000");
    }

    @Test
    void rejectsInvalidAccountHierarchyLevel() {
        Account lvl1 = new Account(null, "1", "الأصول", 1, AccountType.ASSET);
        assertThatThrownBy(() -> new Account(lvl1, "1101", "خطأ", 3, AccountType.ASSET))
                .isInstanceOf(IllegalStateException.class);
    }
}
