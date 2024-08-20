package com.expense.expense_tracker.category;

import com.expense.expense_tracker.contants.Type;
import com.expense.expense_tracker.user.User;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CategoryResponse {
    private Long id;
    private Type type;
    private String name;
    private String description;
    private String icon;
    private String color;
    private Long userId;
}
