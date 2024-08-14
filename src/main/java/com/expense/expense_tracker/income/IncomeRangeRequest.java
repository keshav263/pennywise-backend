package com.expense.expense_tracker.income;

import lombok.Data;

import java.util.Date;

@Data
public class IncomeRangeRequest {
    public Date startDate;
    public Date endDate;
}
