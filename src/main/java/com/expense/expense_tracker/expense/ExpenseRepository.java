package com.expense.expense_tracker.expense;

import com.expense.expense_tracker.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense,Long> {
    @Query("Select SUM(i.amount) from Expense i where i.user=:user AND i.accountType='CASH' ")
    Long getTotalExpenseByCash(@Param("user") User user);

    @Query("Select SUM(i.amount) from Expense i where i.user=:user AND i.accountType='CARD' ")
    Long getTotalExpenseByCard(@Param("user") User user);

    @Query("Select SUM(i.amount) from Expense i where i.user=:user AND i.accountType='ACCOUNTS' ")
    Long getTotalExpenseByAccount(@Param("user") User user);

    @Query("Select SUM(i.amount) from Expense i where i.user=:user")
    Long getTotalExpense(@Param("user") User user);

    @Query("Select e from Expense e where e.user=:user and e.date between :startDate and :endDate ")
    List<Expense> getExpensesInRange(@Param("user") User user,
                                     @Param("startDate") Date startDate,
                                     @Param("endDate") Date endDate);
}
