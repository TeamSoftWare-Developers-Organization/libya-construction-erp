CREATE TABLE projects (
    id UUID PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    client_name VARCHAR(255) NOT NULL,
    contract_value_lyd NUMERIC(19, 3) NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE chart_of_accounts (
    id UUID PRIMARY KEY,
    parent_id UUID REFERENCES chart_of_accounts(id),
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    level INTEGER NOT NULL,
    type VARCHAR(30) NOT NULL
);

CREATE INDEX idx_coa_level ON chart_of_accounts(level);
CREATE INDEX idx_coa_parent ON chart_of_accounts(parent_id);

CREATE TABLE contracts (
    id UUID PRIMARY KEY,
    contract_category VARCHAR(31) NOT NULL,
    project_id UUID NOT NULL REFERENCES projects(id),
    contract_number VARCHAR(100) NOT NULL UNIQUE,
    party_name VARCHAR(255) NOT NULL,
    currency VARCHAR(10) NOT NULL,
    exchange_rate_to_lyd NUMERIC(19, 6) NOT NULL,
    total_value NUMERIC(19, 3) NOT NULL,
    retention_percentage NUMERIC(5, 2) NOT NULL,
    advance_payment_percentage NUMERIC(5, 2) NOT NULL
);

CREATE INDEX idx_contracts_project ON contracts(project_id);

CREATE TABLE invoices (
    id UUID PRIMARY KEY,
    invoice_category VARCHAR(31) NOT NULL,
    contract_id UUID NOT NULL REFERENCES contracts(id),
    project_id UUID NOT NULL REFERENCES projects(id),
    invoice_number VARCHAR(100) NOT NULL UNIQUE,
    invoice_date DATE NOT NULL,
    gross_amount NUMERIC(19, 3) NOT NULL,
    retention_amount NUMERIC(19, 3) NOT NULL,
    advance_deduction_amount NUMERIC(19, 3) NOT NULL,
    tax_deduction_amount NUMERIC(19, 3) NOT NULL,
    net_payable_amount NUMERIC(19, 3) NOT NULL,
    currency VARCHAR(10) NOT NULL,
    exchange_rate_to_lyd NUMERIC(19, 6) NOT NULL,
    status VARCHAR(30) NOT NULL,
    approved_by UUID,
    approved_at TIMESTAMP WITH TIME ZONE,
    breakdown VARCHAR(1000)
);

CREATE INDEX idx_invoices_project ON invoices(project_id);
CREATE INDEX idx_invoices_contract ON invoices(contract_id);

CREATE TABLE journal_entries (
    id UUID PRIMARY KEY,
    project_id UUID REFERENCES projects(id),
    reference_no VARCHAR(100) NOT NULL UNIQUE,
    entry_date DATE NOT NULL,
    description VARCHAR(500) NOT NULL,
    automated BOOLEAN NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_je_project ON journal_entries(project_id);

CREATE TABLE journal_lines (
    id UUID PRIMARY KEY,
    journal_entry_id UUID NOT NULL REFERENCES journal_entries(id) ON DELETE CASCADE,
    account_id UUID NOT NULL REFERENCES chart_of_accounts(id),
    debit_amount NUMERIC(19, 3) NOT NULL,
    credit_amount NUMERIC(19, 3) NOT NULL,
    currency VARCHAR(10) NOT NULL,
    debit_lyd NUMERIC(19, 3) NOT NULL,
    credit_lyd NUMERIC(19, 3) NOT NULL
);

CREATE INDEX idx_jl_entry ON journal_lines(journal_entry_id);
CREATE INDEX idx_jl_account ON journal_lines(account_id);
