package com.expense.expense_tracker.recurringtransaction;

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
public class RecurringTransactionService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RecurringTransactionRepository recurringTransactionRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private AccountRepository accountRepository;

    public RecurringTransactionDTO createRecurringExpense(RecurringTransactionDTO recurringTransactionDTO){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));


        Category category = categoryRepository.findById(recurringTransactionDTO.getCategoryId()).orElseThrow(()->new RuntimeException("Category not found"));
        Account account = accountRepository.findById(recurringTransactionDTO.getAccountId()).orElseThrow(()->new RuntimeException("Account not found"));

        Date nextOccurrenceDate = calculateNextOccurrenceDate(
                recurringTransactionDTO.getStartDate(),
                recurringTransactionDTO.getFrequency()
        );

        RecurringTransaction recurringTransaction = RecurringTransaction.builder()
                .name(recurringTransactionDTO.getName())
                .frequency(recurringTransactionDTO.getFrequency())
                .type(recurringTransactionDTO.getType())
                .notes(recurringTransactionDTO.getNotes())
                .amount(recurringTransactionDTO.getAmount())
                .startDate(recurringTransactionDTO.getStartDate())
                .endDate(recurringTransactionDTO.getEndDate())
                .nextOccurrenceDate(nextOccurrenceDate)
                .account(account)
                .category(category)
                .user(user)
                .build();

        recurringTransactionRepository.save(recurringTransaction);

        return RecurringTransactionDTO.builder()
                .name(recurringTransactionDTO.getName())
                .frequency(recurringTransactionDTO.getFrequency())
                .notes(recurringTransactionDTO.getNotes())
                .amount(recurringTransactionDTO.getAmount())
                .startDate(recurringTransactionDTO.getStartDate())
                .endDate(recurringTransactionDTO.getEndDate())
                .categoryId(recurringTransaction.getCategory().getId())
                .accountId(recurringTransaction.getAccount().getId())
                .nextOccurrenceDate(recurringTransaction.getNextOccurrenceDate())
                .id(recurringTransaction.getId())
                .success(true)
                .message("Recurring expense created successfully")
                .build();
    }

    public RecurringTransactionDTO editRecurringExpense(Long id, RecurringTransactionDTO recurringTransactionDTO) {
        RecurringTransaction recurringTransaction = recurringTransactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recurring expense not found"));

        Category category = categoryRepository.findById(recurringTransactionDTO.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Account account = accountRepository.findById(recurringTransactionDTO.getAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        recurringTransaction.setName(recurringTransactionDTO.getName());
        recurringTransaction.setAmount(recurringTransactionDTO.getAmount());
        recurringTransaction.setStartDate(recurringTransactionDTO.getStartDate());
        recurringTransaction.setEndDate(recurringTransactionDTO.getEndDate());
        recurringTransaction.setFrequency(recurringTransactionDTO.getFrequency());
        recurringTransaction.setType(recurringTransactionDTO.getType());
        recurringTransaction.setCategory(category);
        recurringTransaction.setAccount(account);
        recurringTransaction.setNotes(recurringTransactionDTO.getNotes());
        recurringTransaction.setNextOccurrenceDate(calculateNextOccurrenceDate(recurringTransactionDTO.getStartDate(), recurringTransactionDTO.getFrequency()));

        recurringTransactionRepository.save(recurringTransaction);

        return RecurringTransactionDTO.builder()
                .name(recurringTransaction.getName())
                .frequency(recurringTransaction.getFrequency())
                .notes(recurringTransaction.getNotes())
                .amount(recurringTransaction.getAmount())
                .startDate(recurringTransaction.getStartDate())
                .endDate(recurringTransaction.getEndDate())
                .categoryId(recurringTransaction.getCategory().getId())
                .nextOccurrenceDate(recurringTransaction.getNextOccurrenceDate())
                .accountId(recurringTransactionDTO.getAccountId())
                .id(recurringTransaction.getId())
                .success(true)
                .message("Recurring expense edited successfully")
                .build();
    }

    // Delete Recurring Expense
    public RecurringTransactionDTO deleteRecurringExpense(Long id) {
        RecurringTransaction recurringExpense = recurringTransactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recurring expense not found"));

        recurringTransactionRepository.delete(recurringExpense);

        return RecurringTransactionDTO.builder()
                .success(true)
                .message("Recurring expense deleted successfully")
                .build();
    }

    public List<RecurringTransactionDTO> getAllRecurringExpensesForUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<RecurringTransaction> recurringExpenses = recurringTransactionRepository.findByUser(user);

        return recurringExpenses.stream()
                .map(expense -> convertToDTO(expense, null))
                .collect(Collectors.toList());
    }

    private RecurringTransactionDTO convertToDTO(RecurringTransaction recurringExpense, String message) {
        return RecurringTransactionDTO.builder()
                .id(recurringExpense.getId())
                .name(recurringExpense.getName())
                .frequency(recurringExpense.getFrequency())
                .notes(recurringExpense.getNotes())
                .type(recurringExpense.getType())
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
