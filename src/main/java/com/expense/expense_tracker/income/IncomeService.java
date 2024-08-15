package com.expense.expense_tracker.income;


import com.expense.expense_tracker.category.Category;
import com.expense.expense_tracker.category.CategoryRepository;
import com.expense.expense_tracker.user.User;
import com.expense.expense_tracker.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IncomeService {
    private final IncomeRepository incomeRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public IncomeResponse createIncome(IncomeRequest incomeRequest){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        Category category = categoryRepository.findById(incomeRequest.getCategoryId()).orElseThrow(()->new RuntimeException("Category not found"));
        Income income= incomeRepository
                .save(Income.builder()
                        .amount(incomeRequest.getAmount())
                        .user(user)
                        .notes(incomeRequest.getNotes())
                        .date(incomeRequest.getDate())
                        .accountType(incomeRequest.getAccountType())
                        .category(category).build()
                );

        return IncomeResponse.builder().id(income.getId()).amount(income.getAmount()).category(income.getCategory().getName()).date(income.getDate()).notes(income.getNotes()).accountType(income.getAccountType()).userId(income.getUser().getId()).build();
    }


    public IncomeResponse editIncome(IncomeRequest incomeRequest,Long id){
        Income income=incomeRepository.findById(id).orElseThrow(()->new RuntimeException("Income not found"));
        Category category = categoryRepository.findById(incomeRequest.getCategoryId()).orElseThrow(()->new RuntimeException("Category not found"));
        income.setCategory(category);
        income.setAccountType(incomeRequest.getAccountType());
        income.setAmount(incomeRequest.getAmount());
        income.setDate(incomeRequest.getDate());
        income.setNotes(incomeRequest.getNotes());
        Income newIncome = incomeRepository.save(income);
        return IncomeResponse.builder().id(newIncome.getId()).amount(newIncome.getAmount()).category(newIncome.getCategory().getName()).date(newIncome.getDate()).notes(newIncome.getNotes()).accountType(newIncome.getAccountType()).userId(newIncome.getUser().getId()).build();
    }

    public void deleteIncome(Long id){
        Income income=incomeRepository.findById(id).orElseThrow(()->new RuntimeException("Income not found"));
        incomeRepository.delete(income);
    }

    public List<IncomeResponse> getAllIncomes(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        return incomeRepository.findByUser(user).stream().map(income -> new IncomeResponse(
                        income.getId(),
                        income.getAmount(),
                        income.getCategory().getName(),
                        income.getDate(),
                        income.getNotes(),
                        income.getAccountType(),
                        income.getUser().getId()
                ))
                .toList();

    }

    public Long getTotalIncome(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        return incomeRepository.getTotalIncome(user);
    }

    public Long getTotalIncomeCash(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        return incomeRepository.getTotalIncomeByCash(user);
    }

    public Long getTotalIncomeCard(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        return incomeRepository.getTotalIncomeByCard(user);
    }

    public Long getTotalIncomeAccount(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        return incomeRepository.getTotalIncomeByAccount(user);
    }

    public List<IncomeResponse> getAllIncomeInRange(Date startDate, Date endDate){
        Authentication authentication=SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        List<Income> incomes = incomeRepository.getIncomeInRange(user,startDate,endDate);
        return incomes.stream()
                .map(income -> new IncomeResponse(
                        income.getId(),
                        income.getAmount(),
                        income.getCategory().getName(),
                        income.getDate(),
                        income.getNotes(),
                        income.getAccountType(),
                        income.getUser().getId()
                ))
                .toList();
    }

}
