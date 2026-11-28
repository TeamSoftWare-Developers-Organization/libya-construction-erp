package com.erp;

import com.erp.command.invoice.ApproveInvoiceCommand;
import com.erp.core.cqrs.ApplicationBus;
import com.erp.domain.contracts.InvoiceStatus;
import com.erp.infrastructure.config.RabbitMqConfig;
import com.erp.infrastructure.persistence.InvoiceRepository;
import com.erp.query.accounting.AccountView;
import com.erp.query.accounting.AllProjectsFinancialDashboardQuery;
import com.erp.query.accounting.ChartOfAccountsQuery;
import com.erp.query.accounting.FinancialSummary;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
class ErpCoreIntegrationTest {

    private static final UUID SEEDED_INVOICE_ID = UUID.fromString("c1111111-1111-1111-1111-111111111111");
    private static final UUID SEEDED_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Autowired
    private ApplicationBus applicationBus;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @MockBean
    private StringRedisTemplate redisTemplate;

    @MockBean
    private RabbitTemplate rabbitTemplate;

    @Test
    @SuppressWarnings("unchecked")
    void executesCqsWorkflowFromInvoiceApprovalToFinancialDashboard() {
        ValueOperations<String, String> valueOps = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenReturn(true);

        List<AccountView> level4Accounts = applicationBus.executeQuery(new ChartOfAccountsQuery(4));
        assertThat(level4Accounts).isNotEmpty();
        assertThat(level4Accounts.getFirst().parent()).isNotNull();

        UUID approvedId = applicationBus.executeCommand(new ApproveInvoiceCommand(SEEDED_INVOICE_ID, SEEDED_USER_ID));
        assertThat(approvedId).isEqualTo(SEEDED_INVOICE_ID);

        var approvedInvoice = invoiceRepository.findById(SEEDED_INVOICE_ID).orElseThrow();
        assertThat(approvedInvoice.getStatus()).isEqualTo(InvoiceStatus.APPROVED);
        assertThat(approvedInvoice.getNetPayableAmount()).isEqualByComparingTo("85000.000");

        verify(rabbitTemplate).convertAndSend(
                eq(RabbitMqConfig.ERP_EVENTS_EXCHANGE),
                eq(RabbitMqConfig.INVOICE_APPROVED_ROUTING_KEY),
                eq(SEEDED_INVOICE_ID.toString())
        );

        List<FinancialSummary> dashboard = applicationBus.executeQuery(new AllProjectsFinancialDashboardQuery());
        assertThat(dashboard).hasSize(1);
        FinancialSummary summary = dashboard.getFirst();
        assertThat(summary.totalRevenueLyd()).isEqualByComparingTo("100000.000");
        assertThat(summary.netProfitLyd()).isEqualByComparingTo("100000.000");

        // Re-approving an already approved invoice must fail
        assertThatThrownBy(() -> applicationBus.executeCommand(new ApproveInvoiceCommand(SEEDED_INVOICE_ID, SEEDED_USER_ID)))
                .isInstanceOf(IllegalStateException.class);
    }
}
