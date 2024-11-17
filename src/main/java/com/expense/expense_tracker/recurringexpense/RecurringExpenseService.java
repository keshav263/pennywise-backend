package com.expense.expense_tracker.recurringexpense;

import com.expense.expense_tracker.category.Category;
import com.expense.expense_tracker.category.CategoryRepository;
import com.expense.expense_tracker.contants.Frequency;
import com.expense.expense_tracker.user.User;

import com.expense.expense_tracker.user.UserRepository;
import com.expense.expense_tracker.user.account.Account;
import com.expense.expense_tracker.user.account.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecurringExpenseService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RecurringExpenseRepository recurringExpenseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private AccountRepository accountRepository;

    public RecurringExpenseDTO createRecurringExpense(RecurringExpenseDTO recurringExpenseRequest){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));


        Category category = categoryRepository.findById(recurringExpenseRequest.getCategoryId()).orElseThrow(()->new RuntimeException("Category not found"));
        Account account = accountRepository.findById(recurringExpenseRequest.getAccountId()).orElseThrow(()->new RuntimeException("Account not found"));

        Date nextOccurrenceDate = calculateNextOccurrenceDate(
                recurringExpenseRequest.getStartDate(),
                recurringExpenseRequest.getFrequency()
        );

        RecurringExpense recurringExpense = RecurringExpense.builder()
                .name(recurringExpenseRequest.getName())
                .frequency(recurringExpenseRequest.getFrequency())
                .notes(recurringExpenseRequest.getNotes())
                .amount(recurringExpenseRequest.getAmount())
                .startDate(recurringExpenseRequest.getStartDate())
                .endDate(recurringExpenseRequest.getEndDate())
                .nextOccurrenceDate(nextOccurrenceDate)
                .account(account)
                .category(category)
                .user(user)
                .build();

        recurringExpenseRepository.save(recurringExpense);

        return RecurringExpenseDTO.builder()
                .name(recurringExpenseRequest.getName())
                .frequency(recurringExpenseRequest.getFrequency())
                .notes(recurringExpenseRequest.getNotes())
                .amount(recurringExpenseRequest.getAmount())
                .startDate(recurringExpenseRequest.getStartDate())
                .endDate(recurringExpenseRequest.getEndDate())
                .categoryId(recurringExpense.getCategory().getId())
                .accountId(recurringExpense.getAccount().getId())
                .nextOccurrenceDate(recurringExpense.getNextOccurrenceDate())
                .id(recurringExpense.getId())
                .success(true)
                .message("Recurring expense created successfully")
                .build();
    }

    public RecurringExpenseDTO editRecurringExpense(Long id, RecurringExpenseDTO recurringExpenseRequest) {
        RecurringExpense recurringExpense = recurringExpenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recurring expense not found"));

        Category category = categoryRepository.findById(recurringExpenseRequest.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Account account = accountRepository.findById(recurringExpenseRequest.getAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        recurringExpense.setName(recurringExpenseRequest.getName());
        recurringExpense.setAmount(recurringExpenseRequest.getAmount());
        recurringExpense.setStartDate(recurringExpenseRequest.getStartDate());
        recurringExpense.setEndDate(recurringExpenseRequest.getEndDate());
        recurringExpense.setFrequency(recurringExpenseRequest.getFrequency());
        recurringExpense.setCategory(category);
        recurringExpense.setAccount(account);
        recurringExpense.setNotes(recurringExpenseRequest.getNotes());
        recurringExpense.setNextOccurrenceDate(calculateNextOccurrenceDate(recurringExpenseRequest.getStartDate(), recurringExpenseRequest.getFrequency()));

        recurringExpenseRepository.save(recurringExpense);

        return RecurringExpenseDTO.builder()
                .name(recurringExpense.getName())
                .frequency(recurringExpense.getFrequency())
                .notes(recurringExpense.getNotes())
                .amount(recurringExpense.getAmount())
                .startDate(recurringExpense.getStartDate())
                .endDate(recurringExpense.getEndDate())
                .categoryId(recurringExpense.getCategory().getId())
                .nextOccurrenceDate(recurringExpense.getNextOccurrenceDate())
                .accountId(recurringExpenseRequest.getAccountId())
                .id(recurringExpense.getId())
                .success(true)
                .message("Recurring expense edited successfully")
                .build();
    }

    // Delete Recurring Expense
    public RecurringExpenseDTO deleteRecurringExpense(Long id) {
        RecurringExpense recurringExpense = recurringExpenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recurring expense not found"));

        recurringExpenseRepository.delete(recurringExpense);

        return RecurringExpenseDTO.builder()
                .success(true)
                .message("Recurring expense deleted successfully")
                .build();
    }

    public List<RecurringExpenseDTO> getAllRecurringExpensesForUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<RecurringExpense> recurringExpenses = recurringExpenseRepository.findByUser(user);

        return recurringExpenses.stream()
                .map(expense -> convertToDTO(expense, null))
                .collect(Collectors.toList());
    }

    private RecurringExpenseDTO convertToDTO(RecurringExpense recurringExpense, String message) {
        return RecurringExpenseDTO.builder()
                .id(recurringExpense.getId())
                .name(recurringExpense.getName())
                .frequency(recurringExpense.getFrequency())
                .notes(recurringExpense.getNotes())
                .amount(recurringExpense.getAmount())
                .startDate(recurringExpense.getStartDate())
                .endDate(recurringExpense.getEndDate())
                .accountId(recurringExpense.getAccount().getId())
                .nextOccurrenceDate(recurringExpense.getNextOccurrenceDate())
                .categoryId(recurringExpense.getCategory().getId())
                .success(message != null)
                .message(message)
                .build();
    }



    private Date calculateNextOccurrenceDate(Date startDate, Frequency frequency) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startDate);

        switch (frequency) {
            case DAILY:
                calendar.add(Calendar.DAY_OF_MONTH, 1);
                break;
            case WEEKLY:
                calendar.add(Calendar.WEEK_OF_YEAR, 1);
                break;
            case MONTHLY:
                calendar.add(Calendar.MONTH, 1);
                break;
            case YEARLY:
                calendar.add(Calendar.YEAR, 1);
                break;
            default:
                throw new IllegalArgumentException("Unsupported frequency: " + frequency);
        }

        return calendar.getTime();
    }

}
