package com.erp.query.accounting;

import com.erp.core.cqrs.QueryHandler;
import com.erp.domain.accounting.AccountType;
import com.erp.domain.projects.Project;
import com.erp.infrastructure.persistence.JournalEntryRepository;
import com.erp.infrastructure.persistence.ProjectRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.UUID;

@Service
public class ProjectFinancialSummaryHandler implements QueryHandler<ProjectFinancialSummaryQuery, FinancialSummary> {

    private final ProjectRepository projectRepository;
    private final JournalEntryRepository journalEntryRepository;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public ProjectFinancialSummaryHandler(ProjectRepository projectRepository,
                                          JournalEntryRepository journalEntryRepository,
                                          StringRedisTemplate redisTemplate,
                                          ObjectMapper objectMapper) {
        this.projectRepository = projectRepository;
        this.journalEntryRepository = journalEntryRepository;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public FinancialSummary handle(ProjectFinancialSummaryQuery query) {
        String cacheKey = "cache:financial_summary:" + query.projectId();
        try {
            String cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                return objectMapper.readValue(cached, FinancialSummary.class);
            }
        } catch (Exception ignored) {
            // Fall through to DB read model if Redis is unavailable
        }

        Project project = projectRepository.findById(query.projectId())
                .orElseThrow(() -> new IllegalArgumentException("المشروع غير موجود: " + query.projectId()));

        FinancialSummary summary = computeSummary(project);
        try {
            redisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(summary), Duration.ofMinutes(10));
        } catch (Exception ignored) {
        }
        return summary;
    }

    FinancialSummary computeSummary(Project project) {
        UUID projectId = project.getId();
        BigDecimal totalRevenue = journalEntryRepository.sumCreditMinusDebitLydByProjectAndType(projectId, AccountType.REVENUE)
                .setScale(3, RoundingMode.HALF_UP);
        BigDecimal totalExpenses = journalEntryRepository.sumDebitMinusCreditLydByProjectAndType(projectId, AccountType.EXPENSE)
                .setScale(3, RoundingMode.HALF_UP);
        BigDecimal netProfit = totalRevenue.subtract(totalExpenses).setScale(3, RoundingMode.HALF_UP);

        BigDecimal profitMarginPct = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (totalRevenue.compareTo(BigDecimal.ZERO) > 0) {
            profitMarginPct = netProfit.multiply(BigDecimal.valueOf(100))
                    .divide(totalRevenue, 2, RoundingMode.HALF_UP);
        }

        return new FinancialSummary(
                projectId,
                project.getName(),
                project.getContractValueLyd(),
                totalRevenue,
                totalExpenses,
                netProfit,
                profitMarginPct
        );
    }
}
