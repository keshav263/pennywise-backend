package com.expense.expense_tracker.income;

import com.expense.expense_tracker.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface IncomeRepository extends JpaRepository<Income,Long> {
    List<Income> findByUser(User user);

    @Query("Select SUM(i.amount) from Income i where i.user=:user AND i.accountType='CASH' ")
    Long getTotalIncomeByCash(@Param("user") User user);

    @Query("Select SUM(i.amount) from Income i where i.user=:user AND i.accountType='CARD' ")
    Long getTotalIncomeByCard(@Param("user") User user);

    @Query("Select SUM(i.amount) from Income i where i.user=:user AND i.accountType='ACCOUNTS' ")
    Long getTotalIncomeByAccount(@Param("user") User user);

    @Query("Select SUM(i.amount) from Income i where i.user=:user")
    Long getTotalIncome(@Param("user") User user);

}


