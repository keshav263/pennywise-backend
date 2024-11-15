package com.expense.expense_tracker.user.account.accountTransfer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountTransferRepository extends JpaRepository<AccountTransfer,Long> {
    List<AccountTransfer> findByUserId(Long userId);
}
