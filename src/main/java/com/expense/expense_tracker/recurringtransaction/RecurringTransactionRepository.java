package com.expense.expense_tracker.recurringtransaction;

import com.expense.expense_tracker.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Date;
import java.util.List;

public interface RecurringTransactionRepository extends JpaRepository<RecurringTransaction, Long> {
    List<RecurringTransaction> findByUser(User user);

    @Query("SELECT r FROM RecurringTransaction r WHERE DATE(r.nextOccurrenceDate) = DATE(:today)")
    List<RecurringTransaction> findAllByNextOccurrenceDate(Date today);

}
