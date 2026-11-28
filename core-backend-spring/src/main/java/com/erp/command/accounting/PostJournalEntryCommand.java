package com.erp.command.accounting;

import com.erp.core.cqrs.Command;
import com.erp.domain.accounting.JournalEntry;

import java.math.BigDecimal;
import java.util.UUID;

public record PostJournalEntryCommand(
        UUID projectId,
        String description,
        BigDecimal amountLyd,
        String debitAccountCode,
        String creditAccountCode
) implements Command<JournalEntry> {
}
