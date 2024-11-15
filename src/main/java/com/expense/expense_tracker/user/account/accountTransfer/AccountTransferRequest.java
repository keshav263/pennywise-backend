package com.expense.expense_tracker.user.account.accountTransfer;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AccountTransferRequest {
    private Long fromAccountId;
    private Long toAccountId;
    private String notes;
    private Long amount;
}
