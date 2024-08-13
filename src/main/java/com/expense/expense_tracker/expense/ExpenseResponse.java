package com.expense.expense_tracker.expense;

import com.expense.expense_tracker.contants.AccountType;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class ExpenseResponse {
    private Long id;
    private Category category;
    private AccountType accountType;
    private Long amount;
    private Date date;
    private Long userId; // Or any other field you want to include
}