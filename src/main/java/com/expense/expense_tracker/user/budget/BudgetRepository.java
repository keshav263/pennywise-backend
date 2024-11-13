package com.expense.expense_tracker.user.budget;

import com.expense.expense_tracker.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BudgetRepository extends JpaRepository<Budget,Long> {
    List<Budget> findByUser(User user);
    void deleteAllByUser(User user);
}
