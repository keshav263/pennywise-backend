package com.expense.expense_tracker.income;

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
public class IncomeResponse {
    private String type;
    private Long id;
    private Long amount;
    private Category category;
    private Date date;
    private String notes;
    private Long account;
}