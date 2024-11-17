package com.expense.expense_tracker.recurringexpense;

import com.expense.expense_tracker.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Date;
import java.util.List;

public interface RecurringExpenseRepository extends JpaRepository<RecurringExpense, Long> {
    List<RecurringExpense> findByUser(User user);

    @Query("SELECT r FROM RecurringExpense r WHERE DATE(r.nextOccurrenceDate) = DATE(:today)")
    List<RecurringExpense> findAllByNextOccurrenceDate(Date today);

}
