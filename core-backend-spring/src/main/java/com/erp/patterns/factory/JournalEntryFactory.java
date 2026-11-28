package com.erp.patterns.factory;

import com.erp.domain.accounting.Account;
import com.erp.domain.accounting.JournalEntry;
import com.erp.domain.accounting.JournalLine;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Factory producing balanced multi-currency JournalEntries converted to LYD.
 */
@Component
public class JournalEntryFactory {

    public JournalEntry createOwnerInvoiceEntry(
            UUID projectId,
            String invoiceNo,
            BigDecimal grossAmount,
            BigDecimal netPayable,
            BigDecimal retentionAmount,
            String currency,
            BigDecimal exchangeRateToLyd,
            Account clientReceivableAcc,
            Account retentionReceivableAcc,
            Account projectRevenueAcc
    ) {
        return createOwnerInvoiceEntry(
                projectId,
                invoiceNo,
                grossAmount,
                netPayable,
                retentionAmount,
                BigDecimal.ZERO,
                currency,
                exchangeRateToLyd,
                clientReceivableAcc,
                retentionReceivableAcc,
                null,
                projectRevenueAcc
        );
    }

    public JournalEntry createOwnerInvoiceEntry(
            UUID projectId,
            String invoiceNo,
            BigDecimal grossAmount,
            BigDecimal netPayable,
            BigDecimal retentionAmount,
            BigDecimal advanceDeductionAmount,
            String currency,
            BigDecimal exchangeRateToLyd,
            Account clientReceivableAcc,
            Account retentionReceivableAcc,
            Account advanceLiabilityAcc,
            Account projectRevenueAcc
    ) {
        JournalEntry entry = new JournalEntry(
                projectId,
                LocalDate.now(),
                "قيد استحقاق مستخلص مالك رقم: " + invoiceNo,
                true
        );

        BigDecimal netLyd = toLyd(netPayable, exchangeRateToLyd);
        BigDecimal retentionLyd = toLyd(retentionAmount, exchangeRateToLyd);
        BigDecimal advanceLyd = toLyd(advanceDeductionAmount, exchangeRateToLyd);

        // 1. من حـ/ العملاء (صافي المستحق) - مدين
        entry.addLine(new JournalLine(clientReceivableAcc, netPayable, BigDecimal.ZERO, currency, netLyd));

        // 2. من حـ/ محتجزات ضمان حسن التنفيذ لدى الغير - مدين
        if (retentionAmount.compareTo(BigDecimal.ZERO) > 0) {
            entry.addLine(new JournalLine(retentionReceivableAcc, retentionAmount, BigDecimal.ZERO, currency, retentionLyd));
        }

        // 3. من حـ/ الدفعات المقدمة المستلمة (استرداد الدفعة المقدمة) - مدين
        if (advanceDeductionAmount.compareTo(BigDecimal.ZERO) > 0) {
            if (advanceLiabilityAcc == null) {
                throw new IllegalArgumentException("حساب الدفعات المقدمة مطلوب عند وجود استرداد دفعة مقدمة.");
            }
            entry.addLine(new JournalLine(advanceLiabilityAcc, advanceDeductionAmount, BigDecimal.ZERO, currency, advanceLyd));
        }

        // 4. إلى حـ/ إيرادات المشاريع (إجمالي المستخلص) - دائن
        // Use exact sum of rounded debit LYD amounts to prevent 0.001 FX rounding drift
        BigDecimal totalDebitLyd = netLyd.add(retentionLyd).add(advanceLyd);
        entry.addLine(new JournalLine(projectRevenueAcc, BigDecimal.ZERO, grossAmount, currency, totalDebitLyd));

        entry.validateBalance();
        return entry;
    }

    public JournalEntry createSubcontractorInvoiceEntry(
            UUID projectId,
            String invoiceNo,
            BigDecimal grossAmount,
            BigDecimal netPayable,
            BigDecimal retentionAmount,
            String currency,
            BigDecimal exchangeRateToLyd,
            Account projectExpenseAcc,
            Account subcontractorPayableAcc,
            Account retentionPayableAcc
    ) {
        JournalEntry entry = new JournalEntry(
                projectId,
                LocalDate.now(),
                "قيد استحقاق مستخلص مقاول باطن رقم: " + invoiceNo,
                true
        );

        BigDecimal netLyd = toLyd(netPayable, exchangeRateToLyd);
        BigDecimal retentionLyd = toLyd(retentionAmount, exchangeRateToLyd);
        BigDecimal totalCreditLyd = netLyd.add(retentionLyd);

        // 1. من حـ/ تكاليف مقاولي الباطن - مدين
        entry.addLine(new JournalLine(projectExpenseAcc, grossAmount, BigDecimal.ZERO, currency, totalCreditLyd));

        // 2. إلى حـ/ مقاولي الباطن (صافي المستحق) - دائن
        entry.addLine(new JournalLine(subcontractorPayableAcc, BigDecimal.ZERO, netPayable, currency, netLyd));

        // 3. إلى حـ/ تأمينات ضمان مقاولي الباطن - دائن
        if (retentionAmount.compareTo(BigDecimal.ZERO) > 0) {
            entry.addLine(new JournalLine(retentionPayableAcc, BigDecimal.ZERO, retentionAmount, currency, retentionLyd));
        }

        entry.validateBalance();
        return entry;
    }

    public JournalEntry createManualEntry(
            UUID projectId,
            String description,
            BigDecimal amountLyd,
            Account debitAccount,
            Account creditAccount
    ) {
        BigDecimal normalized = amountLyd.setScale(3, RoundingMode.HALF_UP);
        JournalEntry entry = new JournalEntry(projectId, LocalDate.now(), description, false);
        entry.addLine(new JournalLine(debitAccount, normalized, BigDecimal.ZERO, "LYD", normalized));
        entry.addLine(new JournalLine(creditAccount, BigDecimal.ZERO, normalized, "LYD", normalized));
        entry.validateBalance();
        return entry;
    }

    private BigDecimal toLyd(BigDecimal amount, BigDecimal exchangeRateToLyd) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
        }
        return amount.multiply(exchangeRateToLyd).setScale(3, RoundingMode.HALF_UP);
    }
}
