package com.expense.expense_tracker.expense;

import lombok.Data;

import java.time.LocalDate;
import java.util.Date;

@Data
public class ExpenseRangeRequest {
    public Date startDate;
    public Date endDate;
}
