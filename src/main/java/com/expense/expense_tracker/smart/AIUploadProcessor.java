package com.expense.expense_tracker.smart;

import com.expense.expense_tracker.category.Category;
import com.expense.expense_tracker.category.CategoryRepository;
import com.expense.expense_tracker.category.CategoryResponse;
import com.expense.expense_tracker.category.CategoryService;
import com.expense.expense_tracker.contants.Type;
import com.expense.expense_tracker.expense.Expense;
import com.expense.expense_tracker.expense.ExpenseRepository;
import com.expense.expense_tracker.expense.ExpenseResponse;
import com.expense.expense_tracker.expense.ExpenseService;
import com.expense.expense_tracker.income.Income;
import com.expense.expense_tracker.income.IncomeResponse;
import com.expense.expense_tracker.income.IncomeService;
import com.expense.expense_tracker.user.User;
import com.expense.expense_tracker.user.account.Account;
import com.expense.expense_tracker.user.account.AccountRepository;
import com.expense.expense_tracker.user.account.AccountResponse;
import com.expense.expense_tracker.vo.AIUploadResponse;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class AIUploadProcessor {

    // Mock existing category names in the database
    private List<Category> allCategories = new ArrayList<Category>();

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private IncomeService incomeService;

    // Method to generate random hex color
    private String getRandomHexColor() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        return String.format("#%06x", random.nextInt(0xFFFFFF + 1));
    }

    // Mock method to add new categories
    private void addNewCategories(List<AIUploadResponse.Category> newCategories, User user) {
        List<Category> categoriesToSave = newCategories.stream()
                .map(category -> Category.builder()
                        .name(category.getName())
                        .color(getRandomHexColor())
                        .icon(category.getIcon())
                        .type(Type.EXPENSE)
                        .description("Auto-generated category")
                        .user(user)
                        .build())
                .collect(Collectors.toList());

        categoryRepository.saveAll(categoriesToSave);
        // Logic to persist these categories in the database
        System.out.println("Added the new categories");
    }

    // Mock method to save incomes
    private List<IncomeResponse> saveIncomes(List<AIUploadResponse.Income> incomes, User user, Account account) {
        // Logic to persist incomes in the database

        Map<String, Category> categoryMap = allCategories.stream()
                .collect(Collectors.toMap(Category::getName, category -> category));

        List<Income> incomesToSave = incomes.stream()
                .map(expense -> Income.builder()
                        .notes(expense.getNotes())
                        .category(categoryMap.getOrDefault(expense.getCategory(),null))
                        .date(expense.getDate())
                        .amount((long) expense.getAmount())
                        .account(account)
                        .user(user)
                        .build()
                ).collect(Collectors.toList());

        System.out.println("Saved incomes: " + incomes);

        return incomeService.createBulkIncomes(incomesToSave);
    }

    // Mock method to save expenses
    private List<ExpenseResponse> saveExpenses(List<AIUploadResponse.Expense> expenses, User user, Account account) {
        // Logic to persist expenses in the database

        // Map category names to categories for quick lookup
        Map<String, Category> categoryMap = allCategories.stream()
                .collect(Collectors.toMap(Category::getName, category -> category));



        List<Expense> expensesToSave = expenses.stream()
                        .map(expense -> Expense.builder()
                                .notes(expense.getNotes())
                                .category(categoryMap.getOrDefault(expense.getCategory(),null))
                                .date(expense.getDate())
                                .amount((long) expense.getAmount())
                                .account(account)
                                .user(user)
                                .build()
                        ).collect(Collectors.toList());

        System.out.println("Saved expenses: " + expenses);

        return expenseService.createBulkExpenses(expensesToSave);
    }

    private AccountResponse updateAccountBalance(List<AIUploadResponse.Expense> expenses, List<AIUploadResponse.Income> incomes, User user, Account account){
        // get total expense amount and total income amount, subtract income - expense and save new account balance
        Double totalExpenseAmount = expenses.stream().mapToDouble(AIUploadResponse.Expense::getAmount).sum();
        Double totalIncomeAmount = incomes.stream().mapToDouble(AIUploadResponse.Income::getAmount).sum();

        Double netChange = totalIncomeAmount - totalExpenseAmount;

        account.setBalance((long) (account.getBalance() + netChange));
        System.out.println("Net change: " + netChange);
        System.out.println("New balance: " + account.getBalance());

        accountRepository.save(account);
        return AccountResponse.builder()
                .balance(account.getBalance())
                .id(account.getId())
                .userId(account.getUser().getId())
                .linkedPaymentModes(account.getLinkedPaymentModes())
                .name(account.getName())
                .build();
    }


    // Main processing method
    @Transactional(rollbackOn = Exception.class)
    public SmartUploadResponse processAIUploadResponse(AIUploadResponse response, List<String> categories, User user, Account account
    ) {
        // Step 1: Identify new categories
        List<AIUploadResponse.Category> newCategories = response.getCategories().stream()
                .filter(category -> !categories.contains(category.getName()))
                .collect(Collectors.toList());

        // Step 2: Create new categories
        if (!newCategories.isEmpty()) {
            addNewCategories(newCategories, user);
        }

        allCategories = categoryService.getAll(user);

        List<CategoryResponse> categoryResponses = allCategories.stream().map(category -> CategoryResponse.builder()
                .color(category.getColor())
                .id(category.getId())
                .description(category.getDescription())
                .icon(category.getIcon())
                .name(category.getName())
                .type(category.getType())
                .build()
        ).collect(Collectors.toList());

        List<ExpenseResponse> expenseResponses = saveExpenses(response.getExpenses(), user, account);

        // Step 3: Process incomes and expenses
        List<IncomeResponse> incomeResponses = saveIncomes(response.getIncomes(),user,account);

        AccountResponse accountResponse = updateAccountBalance(response.getExpenses(),response.getIncomes(),user,account);

        SmartUploadResponse smartUploadResponse = SmartUploadResponse.builder()
                .expenseResponses(expenseResponses)
                .incomeResponses(incomeResponses)
                .accountResponse(accountResponse)
                .message("Extracted data successfully")
                .success(true)
                .categoryResponses(categoryResponses)
                .build();

        return smartUploadResponse;
    }
}
