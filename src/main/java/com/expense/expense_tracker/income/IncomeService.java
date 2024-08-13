package com.expense.expense_tracker.income;


import com.expense.expense_tracker.expense.Expense;
import com.expense.expense_tracker.expense.ExpenseResponse;
import com.expense.expense_tracker.user.User;
import com.expense.expense_tracker.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IncomeService {
    private final IncomeRepository incomeRepository;
    private final UserRepository userRepository;

    public Income createIncome(IncomeRequest incomeRequest){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));

        return incomeRepository
                .save(Income.builder()
                        .amount(incomeRequest.getAmount())
                        .user(user)
                        .notes(incomeRequest.getNotes())
                        .date(incomeRequest.getDate())
                        .accountType(incomeRequest.getAccountType())
                        .category(incomeRequest.getCategory()).build()
                );

    }


    public Income editIncome(IncomeRequest incomeRequest,Long id){
        Income income=incomeRepository.findById(id).orElseThrow(()->new RuntimeException("Income not found"));
        income.setCategory(incomeRequest.getCategory());
        income.setAccountType(incomeRequest.getAccountType());
        income.setAmount(incomeRequest.getAmount());
        income.setDate(incomeRequest.getDate());
        income.setNotes(incomeRequest.getNotes());
        return incomeRepository.save(income);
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
                        income.getCategory(),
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

}
