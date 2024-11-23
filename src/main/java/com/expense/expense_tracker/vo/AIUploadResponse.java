package com.expense.expense_tracker.vo;

import lombok.Builder;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
@Builder
public class AIUploadResponse {

    private List<Income> incomes;
    private List<Expense> expenses;
    private List<Category> categories;

    @Data
    @Builder
    public static class Category{
        private String name;
        private String icon;
    }

    // Income class with Builder
    @Data
    @Builder
    public static class Income {
        private double amount;
        private String category;
        private String notes;
        private Date date;
    }

    // Expense class with Builder
    @Data
    @Builder
    public static class Expense {
        private double amount;
        private String category;
        private String notes;
        private Date date;
    }
}
