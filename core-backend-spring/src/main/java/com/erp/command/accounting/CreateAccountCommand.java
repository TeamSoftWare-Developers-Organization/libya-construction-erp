package com.erp.command.accounting;

import com.erp.core.cqrs.Command;
import com.erp.domain.accounting.AccountType;

import java.util.UUID;

public record CreateAccountCommand(
        UUID parentId,
        String code,
        String name,
        int level,
        AccountType type
) implements Command<UUID> {
}
