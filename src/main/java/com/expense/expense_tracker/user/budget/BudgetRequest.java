package com.expense.expense_tracker.user.budget;

import com.expense.expense_tracker.category.Category;
import com.expense.expense_tracker.user.User;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Map;

@Data
@Builder
public class BudgetRequest {
    private YearMonth month;
    private Long totalLimit;
    private Map<Long, Long> categoryLimits;  // Category ID to limit mapping
}
