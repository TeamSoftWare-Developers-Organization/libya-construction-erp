package com.erp.query.accounting;

import com.erp.core.cqrs.QueryHandler;
import com.erp.infrastructure.persistence.ProjectRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;

@Service
public class AllProjectsFinancialDashboardHandler
        implements QueryHandler<AllProjectsFinancialDashboardQuery, List<FinancialSummary>> {

    private static final String CACHE_KEY = "cache:financial_dashboard";

    private final ProjectRepository projectRepository;
    private final ProjectFinancialSummaryHandler summaryCalculator;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public AllProjectsFinancialDashboardHandler(ProjectRepository projectRepository,
                                                ProjectFinancialSummaryHandler summaryCalculator,
                                                StringRedisTemplate redisTemplate,
                                                ObjectMapper objectMapper) {
        this.projectRepository = projectRepository;
        this.summaryCalculator = summaryCalculator;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FinancialSummary> handle(AllProjectsFinancialDashboardQuery query) {
        try {
            String cached = redisTemplate.opsForValue().get(CACHE_KEY);
            if (cached != null) {
                return objectMapper.readValue(cached, new TypeReference<>() {});
            }
        } catch (Exception ignored) {
            // Fall through to DB read model if Redis is unavailable
        }

        List<FinancialSummary> summaries = projectRepository.findAll().stream()
                .map(summaryCalculator::computeSummary)
                .toList();

        try {
            redisTemplate.opsForValue().set(CACHE_KEY, objectMapper.writeValueAsString(summaries), Duration.ofMinutes(10));
        } catch (Exception ignored) {
        }
        return summaries;
    }
}
