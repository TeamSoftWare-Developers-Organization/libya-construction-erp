package com.erp.query.accounting;

import com.erp.core.cqrs.QueryHandler;
import com.erp.domain.accounting.JournalEntry;
import com.erp.infrastructure.persistence.JournalEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JournalEntriesHandler implements QueryHandler<JournalEntriesQuery, List<JournalEntry>> {

    private final JournalEntryRepository journalEntryRepository;

    public JournalEntriesHandler(JournalEntryRepository journalEntryRepository) {
        this.journalEntryRepository = journalEntryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<JournalEntry> handle(JournalEntriesQuery query) {
        if (query.projectId() != null) {
            return journalEntryRepository.findByProjectIdOrderByEntryDateDesc(query.projectId());
        }
        return journalEntryRepository.findAllByOrderByEntryDateDesc();
    }
}
