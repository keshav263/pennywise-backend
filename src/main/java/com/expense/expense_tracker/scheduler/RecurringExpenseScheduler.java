package com.expense.expense_tracker.scheduler;

import com.expense.expense_tracker.contants.Frequency;
import com.expense.expense_tracker.expense.Expense;
import com.expense.expense_tracker.expense.ExpenseRepository;
import com.expense.expense_tracker.recurringexpense.RecurringExpense;
import com.expense.expense_tracker.recurringexpense.RecurringExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Component
public class RecurringExpenseScheduler {

    @Autowired
    private RecurringExpenseRepository recurringExpenseRepository;

    @Autowired
    private ExpenseRepository expenseRepository; // Assuming you have a repository for regular expenses

    public static final String MIDNIGHT_CRON = "0 0 0 * * ?"; // Runs at 12:00 AM

    @Scheduled(cron = MIDNIGHT_CRON, zone = "Asia/Kolkata")
    public void processRecurringExpenses() {
        Date today = new Date();

        // Find all recurring expenses whose next occurrence date matches today
        List<RecurringExpense> recurringExpenses = recurringExpenseRepository.findAllByNextOccurrenceDate(today);

        for (RecurringExpense recurringExpense : recurringExpenses) {
            // Check if the end date exists and if it has passed
            if (recurringExpense.getEndDate() != null && today.after(recurringExpense.getEndDate())) {
                // Skip processing this recurring expense as its end date has passed
                continue;
            }

            // Add a new expense for the recurring expense
            Expense expense = new Expense();
            expense.setAmount(recurringExpense.getAmount());
            expense.setDate(today);
            expense.setCategory(recurringExpense.getCategory());
            expense.setNotes(recurringExpense.getNotes());
            expense.setUser(recurringExpense.getUser());
            expense.setAccount(recurringExpense.getAccount());

            expenseRepository.save(expense);

            // Calculate the next occurrence date
            Date nextOccurrenceDate = calculateNextOccurrenceDate(
                    recurringExpense.getNextOccurrenceDate(),
                    recurringExpense.getFrequency()
            );

            // Check if the calculated next occurrence date exceeds the end date
            if (recurringExpense.getEndDate() != null && nextOccurrenceDate.after(recurringExpense.getEndDate())) {
                // Stop the recurrence by setting next occurrence date to null
                recurringExpense.setNextOccurrenceDate(null);
            } else {
                // Update the next occurrence date
                recurringExpense.setNextOccurrenceDate(nextOccurrenceDate);
            }

            // Save the updated recurring expense
            recurringExpenseRepository.save(recurringExpense);
        }
    }

    private Date calculateNextOccurrenceDate(Date currentOccurrenceDate, Frequency frequency) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currentOccurrenceDate);

        switch (frequency) {
            case DAILY:
                calendar.add(Calendar.DAY_OF_MONTH, 1);
                break;
            case WEEKLY:
                calendar.add(Calendar.WEEK_OF_YEAR, 1);
                break;
            case MONTHLY:
                calendar.add(Calendar.MONTH, 1);
                break;
            case YEARLY:
                calendar.add(Calendar.YEAR, 1);
                break;
            default:
                throw new IllegalArgumentException("Unsupported frequency: " + frequency);
        }

        return calendar.getTime();
    }
}
