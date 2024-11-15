package com.expense.expense_tracker.user.account;

import com.expense.expense_tracker.expense.Expense;
import com.expense.expense_tracker.expense.ExpenseRepository;
import com.expense.expense_tracker.income.Income;
import com.expense.expense_tracker.income.IncomeRepository;
import com.expense.expense_tracker.income.IncomeResponse;
import com.expense.expense_tracker.user.User;
import com.expense.expense_tracker.user.UserRepository;
import jakarta.persistence.Entity;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    @Autowired
    private IncomeRepository incomeRepository;

    @Autowired
    private ExpenseRepository expenseRepository;


    // Fetch all transactions (incomes and expenses) for a particular account
    public List<IncomeResponse> getAllTransactionsForAccount(Long accountId) {
        // Authenticate user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Fetch the account and ensure it belongs to the authenticated user
        Account account = accountRepository.findByIdAndUserId(accountId, user.getId());

        // Fetch all incomes and expenses for the account
        List<Income> incomes = incomeRepository.findByAccountId(accountId);
        List<Expense> expenses = expenseRepository.findByAccountId(accountId);

        // Combine incomes and expenses into one list
        List<IncomeResponse> transactions = new ArrayList<>();

        // Map incomes to transaction responses
        incomes.forEach(income -> transactions.add(
                IncomeResponse.builder()
                        .id(income.getId())
                        .amount(income.getAmount())
                        .date(income.getDate())
                        .type("INCOME")
                        .category(income.getCategory())
                        .account(income.getAccount().getId())
                        .build()));

        // Map expenses to transaction responses
        expenses.forEach(expense -> transactions.add(
                IncomeResponse.builder()
                        .id(expense.getId())
                        .amount(expense.getAmount())
                        .date(expense.getDate())
                        .type("EXPENSE")
                        .category(expense.getCategory())
                        .account(expense.getAccount().getId())
                        .build()));

        // Sort transactions by date (most recent first)
        transactions.sort(Comparator.comparing(IncomeResponse::getDate).reversed());

        return transactions;
    }


    // Create a default "Cash" account during user registration
    public void createDefaultCashAccount(User user) {
        Account cashAccount = Account.builder()
                .name("Cash")
                .balance(0L)  // Default balance for cash account
                .linkedPaymentModes(null)  // Assuming PaymentMode is an enum
                .user(user)
                .build();

        accountRepository.save(cashAccount);
    }

    public AccountResponse createAccount(AccountRequest accountRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Account account = accountRepository.save(Account.builder()
                .name(accountRequest.getName())
                .balance(accountRequest.getBalance())
                .linkedPaymentModes(accountRequest.getLinkedPaymentModes())
                .user(user)
                .build());

        return AccountResponse.builder()
                .id(account.getId())
                .name(account.getName())
                .balance(account.getBalance())
                .linkedPaymentModes(account.getLinkedPaymentModes())
                .userId(account.getUser().getId())
                .build();
    }

    public List<AccountResponse> getAllAccounts() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return accountRepository.findByUserId(user.getId()).stream()
                .map(account -> AccountResponse.builder()
                        .id(account.getId())
                        .name(account.getName())
                        .balance(account.getBalance())
                        .linkedPaymentModes(account.getLinkedPaymentModes())
                        .userId(account.getUser().getId())
                        .build())
                .toList();
    }

    public AccountResponse updateAccount(Long accountId, AccountRequest accountRequest) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setName(accountRequest.getName());
        account.setBalance(accountRequest.getBalance());
        account.setLinkedPaymentModes(accountRequest.getLinkedPaymentModes());

        account = accountRepository.save(account);

        return AccountResponse.builder()
                .id(account.getId())
                .name(account.getName())
                .balance(account.getBalance())
                .linkedPaymentModes(account.getLinkedPaymentModes())
                .userId(account.getUser().getId())
                .build();
    }

    public void deleteAccount(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        boolean hasIncomes = incomeRepository.existsByAccountId(accountId);
        boolean hasExpenses = expenseRepository.existsByAccountId(accountId);

        if (hasIncomes || hasExpenses) {
            throw new RuntimeException("Cannot delete account with associated transactions. Please remove related incomes and expenses first.");
        }

        accountRepository.delete(account);
    }


}
