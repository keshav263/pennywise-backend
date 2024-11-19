package com.expense.expense_tracker.recurringtransaction;

import com.expense.expense_tracker.contants.Frequency;
import com.expense.expense_tracker.contants.Type;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Data
@Builder
public class RecurringTransactionDTO {
    private Long id;
    private String name;
    private Long amount;
    private Long categoryId;
    private Long accountId;
    private Date startDate;
    private Date endDate;
    private Frequency frequency;
    private Type type;
    private String notes;
    private String message;
    private Boolean success;
    private Date nextOccurrenceDate;
}
