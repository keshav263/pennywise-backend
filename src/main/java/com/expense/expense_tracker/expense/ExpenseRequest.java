package com.expense.expense_tracker.expense;

import com.expense.expense_tracker.contants.AccountType;
import lombok.Data;

import java.util.Date;

@Data
public class ExpenseRequest {
    private Long amount;
    private Long categoryId;
    private AccountType accountType;
    private Date date;
    private Long userId;
}

