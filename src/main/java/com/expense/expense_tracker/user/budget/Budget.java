package com.expense.expense_tracker.user.budget;


import com.expense.expense_tracker.category.Category;
import com.expense.expense_tracker.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "budgets")
public class Budget {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private YearMonth month;

    @Column(nullable = false)
    private Long totalLimit;

    @ElementCollection
    @MapKeyJoinColumn(name = "category_id")
    @Column(name = "category_limit")
    @JoinTable(name = "budget_category_limits",
            joinColumns = @JoinColumn(name = "budget_id"))
    private Map<Category, Long> categoryLimits;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id",nullable = false)
    private User user;

}
