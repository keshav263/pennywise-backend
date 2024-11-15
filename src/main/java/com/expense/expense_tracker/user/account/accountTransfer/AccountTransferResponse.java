package com.expense.expense_tracker.user.account.accountTransfer;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class AccountTransferResponse {
    private Long id;
    private Long fromAccountId;
    private Long toAccountId;
    private Long amount;
    private Date date;
    private String notes;
}
