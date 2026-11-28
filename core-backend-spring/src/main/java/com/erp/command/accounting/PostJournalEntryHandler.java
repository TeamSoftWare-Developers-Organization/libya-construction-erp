package com.erp.command.accounting;

import com.erp.core.cqrs.CommandHandler;
import com.erp.domain.accounting.Account;
import com.erp.domain.accounting.JournalEntry;
import com.erp.infrastructure.persistence.AccountRepository;
import com.erp.infrastructure.persistence.JournalEntryRepository;
import com.erp.patterns.factory.JournalEntryFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostJournalEntryHandler implements CommandHandler<PostJournalEntryCommand, JournalEntry> {

    private final AccountRepository accountRepository;
    private final JournalEntryRepository journalEntryRepository;
    private final JournalEntryFactory journalEntryFactory;
    private final StringRedisTemplate redisTemplate;

    public PostJournalEntryHandler(AccountRepository accountRepository,
                                   JournalEntryRepository journalEntryRepository,
                                   JournalEntryFactory journalEntryFactory,
                                   StringRedisTemplate redisTemplate) {
        this.accountRepository = accountRepository;
        this.journalEntryRepository = journalEntryRepository;
        this.journalEntryFactory = journalEntryFactory;
        this.redisTemplate = redisTemplate;
    }

    @Override
    @Transactional
    public JournalEntry handle(PostJournalEntryCommand cmd) {
        Account debit = accountRepository.findByCode(cmd.debitAccountCode())
                .orElseThrow(() -> new IllegalArgumentException("حساب المدين غير موجود: " + cmd.debitAccountCode()));
        Account credit = accountRepository.findByCode(cmd.creditAccountCode())
                .orElseThrow(() -> new IllegalArgumentException("حساب الدائن غير موجود: " + cmd.creditAccountCode()));

        JournalEntry entry = journalEntryFactory.createManualEntry(
                cmd.projectId(),
                cmd.description(),
                cmd.amountLyd(),
                debit,
                credit
        );
        JournalEntry saved = journalEntryRepository.save(entry);

        redisTemplate.delete("cache:financial_dashboard");
        if (cmd.projectId() != null) {
            redisTemplate.delete("cache:financial_summary:" + cmd.projectId());
        }
        return saved;
    }
}
