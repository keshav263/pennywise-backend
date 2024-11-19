package com.expense.expense_tracker.recurringtransaction;

import com.expense.expense_tracker.category.Category;
import com.expense.expense_tracker.contants.Frequency;
import com.expense.expense_tracker.contants.Type;
import com.expense.expense_tracker.user.User;
import com.expense.expense_tracker.user.account.Account;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "recurring_transactions")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RecurringTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name; // e.g., "Monthly Rent", "Daily Coffee"

    @Column(nullable = false)
    private Long amount;

    @ManyToOne(fetch = FetchType.LAZY)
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

    @Column(nullable = false)
    private Type type; // EXPENSE, INCOME

    @Column
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id",nullable = false)
    @JsonIgnore
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
