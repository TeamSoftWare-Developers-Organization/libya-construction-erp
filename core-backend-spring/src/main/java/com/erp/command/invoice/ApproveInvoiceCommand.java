package com.erp.command.invoice;

import com.erp.core.cqrs.Command;

import java.util.UUID;

public record ApproveInvoiceCommand(UUID invoiceId, UUID approvedByUserId) implements Command<UUID> {
}
