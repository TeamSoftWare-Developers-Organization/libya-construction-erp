package com.erp.graphql;

import com.erp.command.accounting.CreateAccountCommand;
import com.erp.command.accounting.PostJournalEntryCommand;
import com.erp.command.invoice.ApproveInvoiceCommand;
import com.erp.core.cqrs.ApplicationBus;
import com.erp.domain.accounting.AccountType;
import com.erp.domain.accounting.JournalEntry;
import com.erp.query.accounting.AccountView;
import com.erp.query.accounting.AllProjectsFinancialDashboardQuery;
import com.erp.query.accounting.ChartOfAccountsQuery;
import com.erp.query.accounting.FinancialSummary;
import com.erp.query.accounting.JournalEntriesQuery;
import com.erp.query.accounting.ProjectFinancialSummaryQuery;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Controller
public class AccountingGraphQlController {

    // Temporary system actor ID until JWT authentication extracts the principal UUID
    private static final UUID SYSTEM_APPROVER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private final ApplicationBus bus;

    public AccountingGraphQlController(ApplicationBus bus) {
        this.bus = bus;
    }

    @QueryMapping
    public List<AccountView> chartOfAccounts(@Argument Integer level) {
        return bus.executeQuery(new ChartOfAccountsQuery(level));
    }

    @QueryMapping
    public FinancialSummary projectFinancialSummary(@Argument UUID projectId) {
        return bus.executeQuery(new ProjectFinancialSummaryQuery(projectId));
    }

    @QueryMapping
    public List<FinancialSummary> allProjectsFinancialDashboard() {
        return bus.executeQuery(new AllProjectsFinancialDashboardQuery());
    }

    @QueryMapping
    public List<JournalEntry> journalEntries(@Argument UUID projectId) {
        return bus.executeQuery(new JournalEntriesQuery(projectId));
    }

    @MutationMapping
    public UUID createAccount(@Argument UUID parentId,
                              @Argument String code,
                              @Argument String name,
                              @Argument int level,
                              @Argument AccountType type) {
        return bus.executeCommand(new CreateAccountCommand(parentId, code, name, level, type));
    }

    @MutationMapping
    public UUID approveProgressInvoice(@Argument UUID invoiceId) {
        return bus.executeCommand(new ApproveInvoiceCommand(invoiceId, SYSTEM_APPROVER_ID));
    }

    @MutationMapping
    public JournalEntry postJournalEntry(@Argument PostJournalEntryInput input) {
        return bus.executeCommand(new PostJournalEntryCommand(
                input.projectId(),
                input.description(),
                input.amountLyd(),
                input.debitAccountCode(),
                input.creditAccountCode()
        ));
    }

    public record PostJournalEntryInput(
            UUID projectId,
            String description,
            BigDecimal amountLyd,
            String debitAccountCode,
            String creditAccountCode
    ) {
    }
}
