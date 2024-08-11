package com.expense.expense_tracker.expense;

import com.expense.expense_tracker.user.User;
import com.expense.expense_tracker.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    public Expense createExpense(ExpenseRequest expenseRequest){
        User user = userRepository.findById(expenseRequest.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return expenseRepository.save(Expense.builder()
                .amount(expenseRequest.getAmount())
                .date(expenseRequest.getDate())
                .category(expenseRequest.getCategory())
                .user(user)
                .build());
    }

    public List<ExpenseResponse> getAllExpenses(){
        return expenseRepository.findAll().stream()
                .map(expense -> new ExpenseResponse(
                        expense.getId(),
                        expense.getCategory(),
                        expense.getAmount(),
                        expense.getDate(),
                        expense.getUser().getId()
                ))
                .toList();
    }


}
