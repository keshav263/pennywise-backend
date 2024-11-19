package com.expense.expense_tracker.scheduler;

import com.expense.expense_tracker.contants.Frequency;
import com.expense.expense_tracker.expense.Expense;
import com.expense.expense_tracker.expense.ExpenseRepository;
import com.expense.expense_tracker.income.Income;
import com.expense.expense_tracker.income.IncomeRepository;
import com.expense.expense_tracker.recurringtransaction.RecurringTransaction;
import com.expense.expense_tracker.recurringtransaction.RecurringTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Component
public class RecurringTransactionScheduler {

    @Autowired
    private RecurringTransactionRepository recurringTransactionRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private IncomeRepository incomeRepository;

    public static final String MIDNIGHT_CRON = "0 0 0 * * ?"; // Runs at 12:00 AM

    @Scheduled(cron = MIDNIGHT_CRON, zone = "Asia/Kolkata")
    public void processRecurringTransactions() {
        Date today = new Date();

        // Find all recurring transactions whose next occurrence date matches today
        List<RecurringTransaction> recurringTransactions = recurringTransactionRepository.findAllByNextOccurrenceDate(today);

        for (RecurringTransaction recurringTransaction : recurringTransactions) {
            // Skip if the end date has passed
            if (recurringTransaction.getEndDate() != null && today.after(recurringTransaction.getEndDate())) {
                continue;
            }

            if (recurringTransaction.getType().toString().equals("EXPENSE")) {
                // Process as an expense
                Expense expense = new Expense();
                expense.setAmount(recurringTransaction.getAmount());
                expense.setDate(today);
                expense.setCategory(recurringTransaction.getCategory());
                expense.setNotes(recurringTransaction.getNotes());
                expense.setUser(recurringTransaction.getUser());
                expense.setAccount(recurringTransaction.getAccount());

                // Save the expense
                expenseRepository.save(expense);

                // Update the account balance (deduct amount)
                recurringTransaction.getAccount().setBalance(
                        recurringTransaction.getAccount().getBalance() - recurringTransaction.getAmount()
                );
            } else {
                // Process as an income
                Income income = new Income();
                income.setAmount(recurringTransaction.getAmount());
                income.setDate(today);
                income.setCategory(recurringTransaction.getCategory());
                income.setNotes(recurringTransaction.getNotes());
                income.setUser(recurringTransaction.getUser());
                income.setAccount(recurringTransaction.getAccount());

                // Save the income
                incomeRepository.save(income);

                // Update the account balance (add amount)
                recurringTransaction.getAccount().setBalance(
                        recurringTransaction.getAccount().getBalance() + recurringTransaction.getAmount()
                );
            }

            // Calculate the next occurrence date
            Date nextOccurrenceDate = calculateNextOccurrenceDate(
                    recurringTransaction.getNextOccurrenceDate(),
                    recurringTransaction.getFrequency()
            );

            // Stop the recurrence if the next occurrence date exceeds the end date
            if (recurringTransaction.getEndDate() != null && nextOccurrenceDate.after(recurringTransaction.getEndDate())) {
                recurringTransaction.setNextOccurrenceDate(null);
            } else {
                recurringTransaction.setNextOccurrenceDate(nextOccurrenceDate);
            }

            // Save the updated recurring transaction
            recurringTransactionRepository.save(recurringTransaction);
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
