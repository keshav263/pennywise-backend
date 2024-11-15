package com.expense.expense_tracker.expense;

import com.expense.expense_tracker.income.Income;
import com.expense.expense_tracker.user.User;
import com.expense.expense_tracker.user.account.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUser(User user);

    // Get total expense by a specific account
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user = :user AND e.account = :account")
    Long getTotalExpenseByAccount(@Param("user") User user, @Param("account") Account account);

    // Get total expense for a user regardless of account
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user = :user")
    Long getTotalExpense(@Param("user") User user);

    // Get expenses in a specific date range
    @Query("SELECT e FROM Expense e WHERE e.user = :user AND e.date BETWEEN :startDate AND :endDate")
    List<Expense> getExpensesInRange(@Param("user") User user,
                                     @Param("startDate") Date startDate,
                                     @Param("endDate") Date endDate);

    @Query("SELECT e FROM Expense e JOIN FETCH e.category JOIN FETCH e.account JOIN FETCH e.user u WHERE u.id = :userId")
    List<Expense> findAllExpensesWithAssociationsByUser(@Param("userId") Long userId);

    List<Expense> findByAccountId(Long accountId);

    boolean existsByAccountId(Long accountId);

    void deleteAllByUser(User user);
}
