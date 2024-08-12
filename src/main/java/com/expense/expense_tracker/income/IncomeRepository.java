package com.expense.expense_tracker.income;

import com.expense.expense_tracker.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncomeRepository extends JpaRepository<Income,Long> {
    List<Income> findByUser(User user);
}
