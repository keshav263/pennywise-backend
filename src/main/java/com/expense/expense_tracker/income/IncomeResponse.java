package com.expense.expense_tracker.income;

import com.expense.expense_tracker.contants.AccountType;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class IncomeResponse {
    private Long id;
    private Long amount;
    private IncomeCategory category;
    private Date date;
    private String notes;
    private AccountType accountType;
    private Long userId;
}