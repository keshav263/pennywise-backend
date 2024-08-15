package com.expense.expense_tracker.income;

import com.expense.expense_tracker.category.Category;
import com.expense.expense_tracker.contants.AccountType;
import lombok.Data;

import java.util.Date;

@Data
public class IncomeRequest {
    private Long amount;
    private Long categoryId;
    private Date date;
    private String notes;
    private AccountType accountType;
}
