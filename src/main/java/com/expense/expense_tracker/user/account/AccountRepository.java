package com.expense.expense_tracker.user.account;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountRepository extends JpaRepository<Account,Long> {
    List<Account> findByUserId(Long userId);

    Account findByIdAndUserId(Long accountId, Long id);
}
