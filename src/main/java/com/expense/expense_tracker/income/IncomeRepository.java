package com.expense.expense_tracker.income;

import com.expense.expense_tracker.expense.Expense;
import com.expense.expense_tracker.user.User;
import com.expense.expense_tracker.user.account.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

public interface IncomeRepository extends JpaRepository<Income,Long> {
    List<Income> findByUser(User user);

    @Query("Select SUM(i.amount) from Income i where i.user = :user AND i.account = :account")
    Long getTotalIncomeByAccount(@Param("user") User user, @Param("account") Account account);

    @Query("Select SUM(i.amount) from Income i where i.user=:user")
    Long getTotalIncome(@Param("user") User user);

    @Query("Select e from Income e where e.user=:user and e.date between :startDate and :endDate ")
    List<Income> getIncomeInRange(@Param("user") User user,
                                     @Param("startDate") Date startDate,
                                     @Param("endDate") Date endDate);

    @Query("SELECT e FROM Income e where e.user=user")
    List<Income> findAllIncomesWithAssociationsByUser(@Param("user") User user);


    List<Income> findByAccountId(Long accountId);

    boolean existsByAccountId(Long accountId);

    void deleteAllByUser(User user);
}


