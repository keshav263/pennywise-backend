package com.expense.expense_tracker.expense;

import com.expense.expense_tracker.category.Category;
import com.expense.expense_tracker.category.CategoryRepository;
import com.expense.expense_tracker.contants.Type;
import com.expense.expense_tracker.income.Income;
import com.expense.expense_tracker.user.User;
import com.expense.expense_tracker.user.UserRepository;
import com.expense.expense_tracker.user.account.Account;
import com.expense.expense_tracker.user.account.AccountRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.commons.math3.analysis.function.Exp;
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
    private final AccountRepository accountRepository;


    public List<ExpenseResponse> createBulkExpenses(List<Expense> expensesToSave){

        List<Expense> expenses = expenseRepository.saveAll(expensesToSave);

        System.out.println("Added bulk expenses");

        return expenses.stream()
                .map(expense -> ExpenseResponse.builder()
                        .id(expense.getId())
                        .type(Type.EXPENSE.toString())
                        .notes(expense.getNotes())
                        .account(expense.getAccount().getId())
                        .category(expense.getCategory())
                        .date(expense.getDate())
                        .userId(expense.getUser().getId())
                        .amount(expense.getAmount())
                        .build())
                .collect(Collectors.toList());
    }

    public ExpenseResponse createExpense(ExpenseRequest expenseRequest){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));

        Category category = categoryRepository.findById(expenseRequest.getCategoryId()).orElseThrow(()->new RuntimeException("Category not found"));
        Account account = accountRepository.findById(expenseRequest.getAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));
        Expense expense= expenseRepository.save(Expense.builder()
                .amount(expenseRequest.getAmount())
                .date(expenseRequest.getDate())
                .notes(expenseRequest.getNotes())
                .category(category)
                .account(account)
                .user(user)
                .build());

        updateAccountBalance(account,expense.getAmount(),true);


        return new ExpenseResponse(
                "EXPENSE",
                expense.getId(),
                expense.getCategory(),
                expense.getNotes(),
                expense.getAccount().getId(),
                expense.getAmount(),
                expense.getDate(),
                expense.getUser().getId()
        );
    }

    public ExpenseResponse editExpense(Long id, ExpenseRequest expenseRequest){
        Expense expense= expenseRepository.findById(id).orElseThrow(()-> new RuntimeException("Expense not found"));
        Category category = categoryRepository.findById(expenseRequest.getCategoryId()).orElseThrow(()->new RuntimeException("Category not found"));
        Account oldAccount=expense.getAccount();
        Account newAccount = accountRepository.findById(expenseRequest.getAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        updateAccountBalance(oldAccount,expense.getAmount(),false);

        expense.setAmount(expenseRequest.getAmount());
        expense.setDate(expenseRequest.getDate());
        expense.setCategory(category);
        expense.setAccount(newAccount);
        expense.setNotes(expenseRequest.getNotes());
        Expense newExpense= expenseRepository.save(expense);

        updateAccountBalance(newAccount,newExpense.getAmount(),true);
        return new ExpenseResponse(
                "EXPENSE",
                newExpense.getId(),
                newExpense.getCategory(),
                newExpense.getNotes(),
                newExpense.getAccount().getId(),
                newExpense.getAmount(),
                newExpense.getDate(),
                newExpense.getUser().getId()
        );
    }

    public List<ExpenseResponse> getAllExpenses(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));

        return expenseRepository.findByUser(user).stream()
                .map(expense -> new ExpenseResponse(
                        "EXPENSE",
                        expense.getId(),
                        expense.getCategory(),
                        expense.getNotes(),
                        expense.getAccount().getId(),
                        expense.getAmount(),
                        expense.getDate(),
                        expense.getUser().getId()
                ))
                .toList();
    }

    @Transactional
    public void deleteExpense(Long id){
        Expense expense = expenseRepository.findById(id).orElseThrow(()->new RuntimeException("Id not found"));
        Account account=expense.getAccount();
        updateAccountBalance(account,expense.getAmount(),false);
        expenseRepository.delete(expense);
    }

    public Long getTotalExpense(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        return expenseRepository.getTotalExpense(user);
    }

    public Long getTotalExpenseAccount(Long accountId){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        return expenseRepository.getTotalExpenseByAccount(user,account);
    }

    public List<ExpenseResponse> getAllExpenseInRange(Date startDate, Date endDate){
        Authentication authentication=SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        List<Expense> allResponses= expenseRepository.getExpensesInRange(user,startDate,endDate);
        return allResponses.stream()
                .map(expense -> new ExpenseResponse(
                        "EXPENSE",
                        expense.getId(),
                        expense.getCategory(),
                        expense.getNotes(),
                        expense.getAccount().getId(),
                        expense.getAmount(),
                        expense.getDate(),
                        expense.getUser().getId()
                ))
                .toList();
    }


    private void updateAccountBalance(Account account, Long amount, boolean isAdding) {
        Long newBalance = isAdding
                ? account.getBalance() - amount
                : account.getBalance() + amount;
        account.setBalance(newBalance);
        accountRepository.save(account);
    }


}
