package com.expense.expense_tracker.income;


import com.expense.expense_tracker.category.Category;
import com.expense.expense_tracker.category.CategoryRepository;
import com.expense.expense_tracker.contants.Type;
import com.expense.expense_tracker.expense.Expense;
import com.expense.expense_tracker.expense.ExpenseResponse;
import com.expense.expense_tracker.user.User;
import com.expense.expense_tracker.user.UserRepository;
import com.expense.expense_tracker.user.account.Account;
import com.expense.expense_tracker.user.account.AccountRepository;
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
public class IncomeService {
    private final IncomeRepository incomeRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final AccountRepository accountRepository;

    public List<IncomeResponse> createBulkIncomes(List<Income> incomesToSave){

        List<Income> incomes = incomeRepository.saveAll(incomesToSave);

        System.out.println("Added bulk expenses");

        return incomes.stream()
                .map(expense -> IncomeResponse.builder()
                        .id(expense.getId())
                        .notes(expense.getNotes())
                        .account(expense.getAccount().getId())
                        .category(expense.getCategory())
                        .date(expense.getDate())
                        .type(Type.INCOME.toString())
                        .amount(expense.getAmount())
                        .build())
                .collect(Collectors.toList());
    }

    public IncomeResponse createIncome(IncomeRequest incomeRequest){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        Category category = categoryRepository.findById(incomeRequest.getCategoryId()).orElseThrow(()->new RuntimeException("Category not found"));
        Account account = accountRepository.findById(incomeRequest.getAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));
        Income income= incomeRepository
                .save(Income.builder()
                        .amount(incomeRequest.getAmount())
                        .user(user)
                        .notes(incomeRequest.getNotes())
                        .date(incomeRequest.getDate())
                        .account(account)
                        .category(category).build()
                );

        updateAccountBalance(account, incomeRequest.getAmount(), true);

        return IncomeResponse.builder().id(income.getId()).type("INCOME").amount(income.getAmount()).category(income.getCategory()).date(income.getDate()).notes(income.getNotes()).account(income.getAccount().getId()).build();
    }


    public IncomeResponse editIncome(IncomeRequest incomeRequest,Long id){
        Income income=incomeRepository.findById(id).orElseThrow(()->new RuntimeException("Income not found"));
        Category category = categoryRepository.findById(incomeRequest.getCategoryId()).orElseThrow(()->new RuntimeException("Category not found"));

        Account oldAccount = income.getAccount();
        Account newAccount = accountRepository.findById(incomeRequest.getAccountId())
                .orElseThrow(() -> new RuntimeException("New account not found"));


        updateAccountBalance(oldAccount, income.getAmount(), false);

        income.setCategory(category);
        income.setAccount(newAccount);
        income.setAmount(incomeRequest.getAmount());
        income.setDate(incomeRequest.getDate());
        income.setNotes(incomeRequest.getNotes());
        Income newIncome = incomeRepository.save(income);

        updateAccountBalance(newAccount,income.getAmount(),true);
        return IncomeResponse.builder().id(newIncome.getId()).type("INCOME").amount(newIncome.getAmount()).category(newIncome.getCategory()).date(newIncome.getDate()).notes(newIncome.getNotes()).account(newIncome.getAccount().getId()).build();
    }

    public void deleteIncome(Long id){
        Income income=incomeRepository.findById(id).orElseThrow(()->new RuntimeException("Income not found"));
        updateAccountBalance(income.getAccount(),income.getAmount(),false);
        incomeRepository.delete(income);
    }

    public List<IncomeResponse> getAllIncomes(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        return incomeRepository.findByUser(user).stream().map(income -> new IncomeResponse(
                "INCOME",
                        income.getId(),
                        income.getAmount(),
                        income.getCategory(),
                        income.getDate(),
                        income.getNotes(),
                        income.getAccount().getId()
                ))
                .toList();
    }

    public Long getTotalIncome(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        return incomeRepository.getTotalIncome(user);
    }

    public Long getTotalIncomeAccount(Long accountId){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        return incomeRepository.getTotalIncomeByAccount(user,account);
    }

    public List<IncomeResponse> getAllIncomeInRange(Date startDate, Date endDate){
        Authentication authentication=SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        List<Income> incomes = incomeRepository.getIncomeInRange(user,startDate,endDate);
        return incomes.stream()
                .map(income -> new IncomeResponse(
                        "INCOME",
                        income.getId(),
                        income.getAmount(),
                        income.getCategory(),
                        income.getDate(),
                        income.getNotes(),
                        income.getAccount().getId()
                ))
                .toList();
    }

    private void updateAccountBalance(Account account, Long amount, boolean isAdding) {
        Long newBalance = isAdding
                ? account.getBalance() + amount
                : account.getBalance() - amount;
        account.setBalance(newBalance);
        accountRepository.save(account);
    }


}
