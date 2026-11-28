package com.erp.query.accounting;

import java.math.BigDecimal;
import java.util.UUID;

public record FinancialSummary(
        UUID projectId,
        String projectName,
        BigDecimal contractValueLyd,
        BigDecimal totalRevenueLyd,
        BigDecimal totalExpensesLyd,
        BigDecimal netProfitLyd,
        BigDecimal profitMarginPct
) {
}
