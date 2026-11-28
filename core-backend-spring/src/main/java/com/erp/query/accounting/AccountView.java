package com.erp.query.accounting;

import com.erp.domain.accounting.AccountType;

import java.util.UUID;

public record AccountView(
        UUID id,
        String code,
        String name,
        int level,
        AccountType type,
        AccountView parent
) {
}
