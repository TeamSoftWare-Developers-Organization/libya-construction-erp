package com.erp.query.accounting;

import com.erp.core.cqrs.Query;

import java.util.UUID;

public record ProjectFinancialSummaryQuery(UUID projectId) implements Query<FinancialSummary> {
}
