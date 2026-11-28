package com.erp.query.accounting;

import com.erp.core.cqrs.Query;

import java.util.List;

public record AllProjectsFinancialDashboardQuery() implements Query<List<FinancialSummary>> {
}
