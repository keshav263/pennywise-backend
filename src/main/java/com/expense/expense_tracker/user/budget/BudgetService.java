package com.expense.expense_tracker.user.budget;

import com.expense.expense_tracker.category.Category;
import com.expense.expense_tracker.category.CategoryRepository;
import com.expense.expense_tracker.user.User;
import com.expense.expense_tracker.user.UserRepository;
import com.expense.expense_tracker.user.account.Account;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BudgetService {
    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public BudgetResponse createBudget(BudgetRequest budgetRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<Long, Long> requestCategoryLimits = budgetRequest.getCategoryLimits();
        Map<Category, Long> categoryLimits = new HashMap<>();
        for (Map.Entry<Long, Long> entry : requestCategoryLimits.entrySet()) {
            Long categoryId = entry.getKey();
            Long limit = entry.getValue();
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            categoryLimits.put(category, limit);
        }

        Budget budget = Budget.builder()
                .month(budgetRequest.getMonth())
                .totalLimit(budgetRequest.getTotalLimit())
                .categoryLimits(categoryLimits)
                .user(user)
                .build();

        Budget savedBudget = budgetRepository.save(budget);

        // Convert categoryLimits to Map<Long, Long>
        Map<Long, Long> responseCategoryLimits = new HashMap<>();
        for (Map.Entry<Category, Long> entry : savedBudget.getCategoryLimits().entrySet()) {
            responseCategoryLimits.put(entry.getKey().getId(), entry.getValue());
        }

        return BudgetResponse
               .builder()
                .id(savedBudget.getId())
               .month(savedBudget.getMonth())
               .totalLimit(savedBudget.getTotalLimit())
               .categoryLimits(responseCategoryLimits)
               .userId(savedBudget.getUser().getId())
               .build();
    }

    public BudgetResponse getBudgetForMonth(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Budget not found for this month"));

        // Convert categoryLimits to Map<Long, Long>
        Map<Long, Long> responseCategoryLimits = new HashMap<>();
        for (Map.Entry<Category, Long> entry : budget.getCategoryLimits().entrySet()) {
            responseCategoryLimits.put(entry.getKey().getId(), entry.getValue());
        }


        return BudgetResponse
                .builder()
                .id(budget.getId())
                .month(budget.getMonth())
                .totalLimit(budget.getTotalLimit())
                .categoryLimits(responseCategoryLimits)
                .userId(budget.getUser().getId())
                .build();
    }

    public BudgetResponse updateBudget(Long budgetId, BudgetRequest budgetRequest) {
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new RuntimeException("Budget not found"));

        Map<Long, Long> requestCategoryLimits = budgetRequest.getCategoryLimits();
        Map<Category, Long> categoryLimits = new HashMap<>();
        for (Map.Entry<Long, Long> entry : requestCategoryLimits.entrySet()) {
            Long categoryId = entry.getKey();
            Long limit = entry.getValue();
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            categoryLimits.put(category, limit);
        }

        budget.setTotalLimit(budgetRequest.getTotalLimit());
        budget.setCategoryLimits(categoryLimits);

        Budget updatedBudget = budgetRepository.save(budget);

        // Convert categoryLimits to Map<Long, Long>
        Map<Long, Long> responseCategoryLimits = new HashMap<>();
        for (Map.Entry<Category, Long> entry : updatedBudget.getCategoryLimits().entrySet()) {
            responseCategoryLimits.put(entry.getKey().getId(), entry.getValue());
        }

        return BudgetResponse
                .builder()
                .id(updatedBudget.getId())
                .month(updatedBudget.getMonth())
                .totalLimit(updatedBudget.getTotalLimit())
                .categoryLimits(requestCategoryLimits)
                .userId(updatedBudget.getUser().getId())
                .build();
    }

    public void deleteBudget(Long budgetId) {
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new RuntimeException("Budget not found"));
        budgetRepository.deleteById(budgetId);
    }

    public List<BudgetResponse> getAllBudgets() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return budgetRepository.findByUser(user).stream()
                .map(budget -> {
                    // Convert categoryLimits to Map<Long, Long>
                    Map<Long, Long> responseCategoryLimits = new HashMap<>();
                    for (Map.Entry<Category, Long> entry : budget.getCategoryLimits().entrySet()) {
                        responseCategoryLimits.put(entry.getKey().getId(), entry.getValue());
                    }

                    return BudgetResponse.builder()
                            .id(budget.getId())
                            .month(budget.getMonth())
                            .totalLimit(budget.getTotalLimit())
                            .categoryLimits(responseCategoryLimits)
                            .userId(budget.getUser().getId())
                            .build();
                })
                .toList();
    }


}
