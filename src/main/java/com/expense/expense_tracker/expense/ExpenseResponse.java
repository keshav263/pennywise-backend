package com.expense.expense_tracker.expense;

import com.expense.expense_tracker.category.Category;
import com.expense.expense_tracker.contants.AccountType;
import com.expense.expense_tracker.user.account.Account;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ExpenseResponse {
    private String type;
    private Long id;
    private Category category;
    private String notes;
    private Long account;
    private Long amount;
    private Date date;
    private Long userId; // Or any other field you want to include
}