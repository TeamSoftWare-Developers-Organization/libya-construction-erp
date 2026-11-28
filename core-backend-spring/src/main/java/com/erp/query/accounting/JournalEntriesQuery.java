package com.erp.query.accounting;

import com.erp.core.cqrs.Query;
import com.erp.domain.accounting.JournalEntry;

import java.util.List;
import java.util.UUID;

public record JournalEntriesQuery(UUID projectId) implements Query<List<JournalEntry>> {
}
