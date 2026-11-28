package com.erp.query.accounting;

import com.erp.core.cqrs.QueryHandler;
import com.erp.domain.accounting.Account;
import com.erp.infrastructure.persistence.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ChartOfAccountsHandler implements QueryHandler<ChartOfAccountsQuery, List<AccountView>> {

    private final AccountRepository accountRepository;

    public ChartOfAccountsHandler(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountView> handle(ChartOfAccountsQuery query) {
        List<Account> allAccounts = accountRepository.findAllWithParentOrderByCode();
        Map<UUID, Account> byId = new HashMap<>();
        for (Account account : allAccounts) {
            byId.put(account.getId(), account);
        }

        Map<UUID, AccountView> views = new HashMap<>();
        return allAccounts.stream()
                .filter(acc -> query.level() == null || acc.getLevel() == query.level())
                .map(acc -> toView(acc, byId, views))
                .toList();
    }

    private AccountView toView(Account account, Map<UUID, Account> byId, Map<UUID, AccountView> cache) {
        AccountView existing = cache.get(account.getId());
        if (existing != null) {
            return existing;
        }
        AccountView parentView = null;
        if (account.getParent() != null) {
            Account parentEntity = byId.getOrDefault(account.getParent().getId(), account.getParent());
            parentView = toView(parentEntity, byId, cache);
        }
        AccountView view = new AccountView(
                account.getId(),
                account.getCode(),
                account.getName(),
                account.getLevel(),
                account.getType(),
                parentView
        );
        cache.put(account.getId(), view);
        return view;
    }
}
