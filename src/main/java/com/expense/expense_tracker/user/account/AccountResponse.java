package com.expense.expense_tracker.user.account;

import com.expense.expense_tracker.contants.PaymentMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class AccountResponse {
    private Long id;
    private String name;
    private Long balance;
    private List<PaymentMode> linkedPaymentModes;
    private Long userId;
}
