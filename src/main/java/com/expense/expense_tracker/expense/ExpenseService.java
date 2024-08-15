package com.expense.expense_tracker.expense;

import com.expense.expense_tracker.category.Category;
import com.expense.expense_tracker.category.CategoryRepository;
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
    private final CategoryRepository categoryRepository;

    public ExpenseResponse createExpense(ExpenseRequest expenseRequest){
        User user = userRepository.findById(expenseRequest.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Category category = categoryRepository.findById(expenseRequest.getCategoryId()).orElseThrow(()->new RuntimeException("Category not found"));
        Expense expense= expenseRepository.save(Expense.builder()
                .amount(expenseRequest.getAmount())
                .date(expenseRequest.getDate())
                .category(category)
                .accountType(expenseRequest.getAccountType())
                .user(user)
                .build());

        return new ExpenseResponse(
                expense.getId(),
                expense.getCategory().getName(), // Extract category name
                expense.getAccountType(),
                expense.getAmount(),
                expense.getDate(),
                expense.getUser().getId()
        );
    }

    public ExpenseResponse editExpense(Long id, ExpenseRequest expenseRequest){
        Expense expense= expenseRepository.findById(id).orElseThrow(()-> new RuntimeException("Expense not found"));
        Category category = categoryRepository.findById(expenseRequest.getCategoryId()).orElseThrow(()->new RuntimeException("Category not found"));
        expense.setAmount(expenseRequest.getAmount());
        expense.setDate(expenseRequest.getDate());
        expense.setCategory(category);
        expense.setAccountType(expenseRequest.getAccountType());
        Expense newExpense= expenseRepository.save(expense);
        return new ExpenseResponse(
                newExpense.getId(),
                newExpense.getCategory().getName(), // Extract category name
                newExpense.getAccountType(),
                newExpense.getAmount(),
                newExpense.getDate(),
                newExpense.getUser().getId()
        );
    }

    public List<ExpenseResponse> getAllExpenses(){
        return expenseRepository.findAll().stream()
                .map(expense -> new ExpenseResponse(
                        expense.getId(),
                        expense.getCategory().getName(),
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
                        expense.getCategory().getName(),
                        expense.getAccountType(),
                        expense.getAmount(),
                        expense.getDate(),
                        expense.getUser().getId()
                ))
                .toList();
    }


}
