package com.expense.expense_tracker.expense;

import lombok.Data;

import java.util.Date;

@Data
public class ExpenseRequest {
    private Long amount;
    private Category category;
    private Date date;
    private Long userId;
}

