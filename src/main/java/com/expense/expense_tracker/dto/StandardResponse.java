package com.expense.expense_tracker.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StandardResponse {
    private boolean success;
    private String message;
}
