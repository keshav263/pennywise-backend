package com.expense.expense_tracker.income;

import com.expense.expense_tracker.contants.AccountType;
import lombok.Data;

import java.util.Date;

@Data
public class IncomeRequest {
    private Long amount;
    private IncomeCategory category;
    private Date date;
    private String notes;
    private AccountType accountType;
}
