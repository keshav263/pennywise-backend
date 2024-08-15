package com.expense.expense_tracker.user.account;

import com.expense.expense_tracker.contants.PaymentMode;
import com.expense.expense_tracker.user.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private String name;

    @Column(nullable = false)
    private Long balance;

    @ElementCollection(targetClass = PaymentMode.class)
    @Enumerated(EnumType.STRING)
    @Column(name = "linked_payment_modes")
    private List<PaymentMode> linkedPaymentModes;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name = "user_id",nullable = false)
    @JsonIgnore
    private User user;
}
