package com.expense.expense_tracker.smart;

import com.expense.expense_tracker.category.CategoryResponse;
import com.expense.expense_tracker.expense.ExpenseResponse;
import com.expense.expense_tracker.income.IncomeResponse;
import com.expense.expense_tracker.user.account.AccountResponse;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SmartUploadResponse {
    private List<CategoryResponse> categoryResponses;
    private List<IncomeResponse> incomeResponses;
    private List<ExpenseResponse> expenseResponses;
    private AccountResponse accountResponse;
    private boolean success;
    private String message;
}
