package com.expense.expense_tracker.user.budget;

import com.expense.expense_tracker.category.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.time.YearMonth;
import java.util.Map;

@Data
@Builder
public class BudgetResponse {
    private Long id;
    private YearMonth month;
    private Long totalLimit;
    private Map<Long, Long> categoryLimits;
    private Long userId;
}
