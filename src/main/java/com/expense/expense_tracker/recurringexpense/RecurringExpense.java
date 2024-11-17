package com.expense.expense_tracker.recurringexpense;

import com.expense.expense_tracker.category.Category;
import com.expense.expense_tracker.contants.Frequency;
import com.expense.expense_tracker.user.User;
import com.expense.expense_tracker.user.account.Account;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.checkerframework.checker.units.qual.C;

import java.util.Date;

@Entity
@Table(name = "recurring_expenses")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RecurringExpense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name; // e.g., "Monthly Rent", "Daily Coffee"

    @Column(nullable = false)
    private Long amount;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false)
    private Date startDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "next_occurrence_date")
    private Date nextOccurrenceDate;

    @Temporal(TemporalType.TIMESTAMP)
    private Date endDate; // Optional: Use for limited-duration recurrences

    @Column(nullable = false)
    private Frequency frequency; // DAILY, WEEKLY, MONTHLY, YEARLY

    @Column
    private String notes;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "account_id",nullable = false)
    @JsonIgnore
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
