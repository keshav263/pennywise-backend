package com.expense.expense_tracker.goal;

import com.expense.expense_tracker.contants.GoalStatus;
import com.expense.expense_tracker.user.User;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;
import org.checkerframework.checker.units.qual.C;

import java.time.LocalDate;

@Entity
@Data
@Builder
public class Goal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String displayPicture;

    @Column(nullable = false)
    private String title;  // Title of the goal (e.g., "Save for Vacation")

    private String description;  // Description of the goal (e.g., "Save $2000 for your dream vacation")

    @Column(nullable = false)
    private Double targetAmount;  // Target amount for the goal (e.g., $2000)

    private Double savedAmount;  // Current progress (e.g., $500)

    private Integer progress;  // Percentage of completion (e.g., 50%)

    @Enumerated(EnumType.STRING)
    private GoalStatus status;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;  // Reference to the user who owns the goal

    @Column(nullable = false)
    private LocalDate startDate;  // Date when the goal was set

    @Column(nullable = false)
    private LocalDate endDate;    // Target date for goal completion

    @Column(nullable = false)
    private Double suggestedMonthlySavings; // AI-calculated or user-defined

    @Column(nullable = false)
    private Double dynamicAdjustmentFactor = 1.0; // Allows scaling based on trends

    @Column(nullable = false)
    private Boolean isSmartGoal; // Tracks if AI suggestions were applied
}
