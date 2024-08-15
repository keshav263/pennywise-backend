package com.expense.expense_tracker.user.account;

import com.expense.expense_tracker.contants.PaymentMode;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class AccountRequest {
    private String name;
    private Long balance;
    private List<PaymentMode> linkedPaymentModes;
}
