package com.erp.command.accounting;

import com.erp.core.cqrs.CommandHandler;
import com.erp.domain.accounting.Account;
import com.erp.infrastructure.persistence.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CreateAccountHandler implements CommandHandler<CreateAccountCommand, UUID> {

    private final AccountRepository accountRepository;

    public CreateAccountHandler(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    @Transactional
    public UUID handle(CreateAccountCommand cmd) {
        if (accountRepository.findByCode(cmd.code()).isPresent()) {
            throw new IllegalArgumentException("رمز الحساب موجود مسبقاً: " + cmd.code());
        }
        Account parent = null;
        if (cmd.parentId() != null) {
            parent = accountRepository.findById(cmd.parentId())
                    .orElseThrow(() -> new IllegalArgumentException("الحساب الأب غير موجود: " + cmd.parentId()));
        }
        Account account = new Account(parent, cmd.code(), cmd.name(), cmd.level(), cmd.type());
        return accountRepository.save(account).getId();
    }
}
