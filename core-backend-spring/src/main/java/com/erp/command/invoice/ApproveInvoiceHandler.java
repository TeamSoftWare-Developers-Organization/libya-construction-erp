package com.erp.command.invoice;

import com.erp.core.cqrs.CommandHandler;
import com.erp.domain.accounting.Account;
import com.erp.domain.accounting.JournalEntry;
import com.erp.domain.contracts.AbstractContract;
import com.erp.domain.contracts.AbstractInvoice;
import com.erp.domain.contracts.OwnerContract;
import com.erp.infrastructure.config.RabbitMqConfig;
import com.erp.infrastructure.persistence.AccountRepository;
import com.erp.infrastructure.persistence.InvoiceRepository;
import com.erp.infrastructure.persistence.JournalEntryRepository;
import com.erp.patterns.decorator.AdvancePaymentDeduction;
import com.erp.patterns.decorator.BaseInvoiceCalculator;
import com.erp.patterns.decorator.InvoiceCalculator;
import com.erp.patterns.decorator.RetentionDeduction;
import com.erp.patterns.factory.JournalEntryFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;

@Service
public class ApproveInvoiceHandler implements CommandHandler<ApproveInvoiceCommand, UUID> {

    private static final String ACC_CLIENT_RECEIVABLE = "1103001";
    private static final String ACC_RETENTION_RECEIVABLE = "1104001";
    private static final String ACC_ADVANCE_LIABILITY = "2103001";
    private static final String ACC_PROJECT_REVENUE = "4101001";
    private static final String ACC_PROJECT_EXPENSE = "5101001";
    private static final String ACC_SUBCONTRACTOR_PAYABLE = "2101001";
    private static final String ACC_RETENTION_PAYABLE = "2102001";

    private final InvoiceRepository invoiceRepository;
    private final AccountRepository accountRepository;
    private final JournalEntryRepository journalEntryRepository;
    private final JournalEntryFactory journalFactory;
    private final RabbitTemplate rabbitTemplate;
    private final StringRedisTemplate redisTemplate;

    public ApproveInvoiceHandler(InvoiceRepository invoiceRepository,
                                 AccountRepository accountRepository,
                                 JournalEntryRepository journalEntryRepository,
                                 JournalEntryFactory journalFactory,
                                 RabbitTemplate rabbitTemplate,
                                 StringRedisTemplate redisTemplate) {
        this.invoiceRepository = invoiceRepository;
        this.accountRepository = accountRepository;
        this.journalEntryRepository = journalEntryRepository;
        this.journalFactory = journalFactory;
        this.rabbitTemplate = rabbitTemplate;
        this.redisTemplate = redisTemplate;
    }

    @Override
    @Transactional
    public UUID handle(ApproveInvoiceCommand cmd) {
        String lockKey = "lock:invoice:" + cmd.invoiceId();
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(lockKey, "LOCKED", Duration.ofSeconds(15));
        if (Boolean.FALSE.equals(acquired)) {
            throw new IllegalStateException("المستخلص قيد الاعتماد حالياً من قبل مستخدم آخر.");
        }

        try {
            AbstractInvoice invoice = invoiceRepository.findWithContractById(cmd.invoiceId())
                    .orElseThrow(() -> new IllegalArgumentException("المستخلص غير موجود: " + cmd.invoiceId()));

            AbstractContract contract = invoice.getContract();
            BigDecimal gross = invoice.getGrossAmount();
            BigDecimal retentionAmount = contract.calculateRetentionAmount(gross);

            // Build deduction chain dynamically via Decorator pattern
            InvoiceCalculator calculator = new BaseInvoiceCalculator(gross);
            if (contract.getRetentionPercentage().compareTo(BigDecimal.ZERO) > 0) {
                calculator = new RetentionDeduction(calculator, gross, contract.getRetentionPercentage());
            }

            BigDecimal advanceDeductionAmount = BigDecimal.ZERO;
            if (contract.getAdvancePaymentPercentage().compareTo(BigDecimal.ZERO) > 0) {
                AdvancePaymentDeduction advanceDecorator =
                        new AdvancePaymentDeduction(calculator, gross, contract.getAdvancePaymentPercentage());
                advanceDeductionAmount = advanceDecorator.getDeductionAmount();
                calculator = advanceDecorator;
            }

            BigDecimal netPayable = calculator.calculateNetPayable();

            JournalEntry entry;
            if (contract instanceof OwnerContract) {
                entry = journalFactory.createOwnerInvoiceEntry(
                        invoice.getProjectId(),
                        invoice.getInvoiceNumber(),
                        gross,
                        netPayable,
                        retentionAmount,
                        advanceDeductionAmount,
                        invoice.getCurrency(),
                        invoice.getExchangeRateToLyd(),
                        requireAccount(ACC_CLIENT_RECEIVABLE),
                        requireAccount(ACC_RETENTION_RECEIVABLE),
                        advanceDeductionAmount.compareTo(BigDecimal.ZERO) > 0 ? requireAccount(ACC_ADVANCE_LIABILITY) : null,
                        requireAccount(ACC_PROJECT_REVENUE)
                );
            } else {
                entry = journalFactory.createSubcontractorInvoiceEntry(
                        invoice.getProjectId(),
                        invoice.getInvoiceNumber(),
                        gross,
                        netPayable,
                        retentionAmount,
                        invoice.getCurrency(),
                        invoice.getExchangeRateToLyd(),
                        requireAccount(ACC_PROJECT_EXPENSE),
                        requireAccount(ACC_SUBCONTRACTOR_PAYABLE),
                        requireAccount(ACC_RETENTION_PAYABLE)
                );
            }

            journalEntryRepository.save(entry);
            invoice.approve(
                    cmd.approvedByUserId(),
                    retentionAmount,
                    advanceDeductionAmount,
                    BigDecimal.ZERO,
                    netPayable,
                    calculator.getBreakdown()
            );
            invoiceRepository.save(invoice);

            // Invalidate cached financial dashboard read models
            redisTemplate.delete("cache:financial_dashboard");
            redisTemplate.delete("cache:financial_summary:" + invoice.getProjectId());

            // Emit event to RabbitMQ for FastAPI AI engine risk & anomaly updates
            rabbitTemplate.convertAndSend(
                    RabbitMqConfig.ERP_EVENTS_EXCHANGE,
                    RabbitMqConfig.INVOICE_APPROVED_ROUTING_KEY,
                    cmd.invoiceId().toString()
            );

            return invoice.getId();
        } finally {
            redisTemplate.delete(lockKey);
        }
    }

    private Account requireAccount(String code) {
        return accountRepository.findByCode(code)
                .orElseThrow(() -> new IllegalStateException("الحساب المحاسبي المطلوب غير موجود في دليل الحسابات: " + code));
    }
}
