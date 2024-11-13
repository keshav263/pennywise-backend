package com.expense.expense_tracker.category;

import com.expense.expense_tracker.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface CategoryRepository extends JpaRepository<Category,Long> {
    List<Category> findByUser(User user);

    void deleteAllByUser(User user);

}
