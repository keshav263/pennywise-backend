package com.expense.expense_tracker.category;

import com.expense.expense_tracker.contants.Type;
import lombok.Data;

@Data
public class CategoryRequest {
    private Type type;
    private String name;
    private String description;
    private String icon;
    private String color;
}
