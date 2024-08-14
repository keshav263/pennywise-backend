package com.expense.expense_tracker.expense;

import com.expense.expense_tracker.income.Income;
import com.expense.expense_tracker.user.User;
import com.expense.expense_tracker.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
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
                .accountType(expenseRequest.getAccountType())
                .user(user)
                .build());
    }

    public Expense editExpense(Long id, ExpenseRequest expenseRequest){
        Expense expense= expenseRepository.findById(id).orElseThrow(()-> new RuntimeException("Expense not found"));
        expense.setAmount(expenseRequest.getAmount());
        expense.setDate(expenseRequest.getDate());
        expense.setCategory(expenseRequest.getCategory());
        expense.setAccountType(expenseRequest.getAccountType());
        return expenseRepository.save(expense);
    }

    public List<ExpenseResponse> getAllExpenses(){
        return expenseRepository.findAll().stream()
                .map(expense -> new ExpenseResponse(
                        expense.getId(),
                        expense.getCategory(),
                        expense.getAccountType(),
                        expense.getAmount(),
                        expense.getDate(),
                        expense.getUser().getId()
                ))
                .toList();
    }

    @Transactional
    public void deleteExpense(Long id){
        Expense expense = expenseRepository.findById(id).orElseThrow(()->new RuntimeException("Id not found"));
        expenseRepository.delete(expense);
    }

    public Long getTotalExpense(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        return expenseRepository.getTotalExpense(user);
    }

    public Long getTotalExpenseCash(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        return expenseRepository.getTotalExpenseByCash(user);
    }

    public Long getTotalExpenseCard(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        return expenseRepository.getTotalExpenseByCard(user);
    }

    public Long getTotalExpenseAccount(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        return expenseRepository.getTotalExpenseByAccount(user);
    }

    public List<ExpenseResponse> getAllExpenseInRange(Date startDate, Date endDate){
        Authentication authentication=SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        List<Expense> allResponses= expenseRepository.getExpensesInRange(user,startDate,endDate);
        return allResponses.stream()
                .map(expense -> new ExpenseResponse(
                        expense.getId(),
                        expense.getCategory(),
                        expense.getAccountType(),
                        expense.getAmount(),
                        expense.getDate(),
                        expense.getUser().getId()
                ))
                .toList();
    }


}
