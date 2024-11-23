package com.expense.expense_tracker.category;


import com.expense.expense_tracker.contants.Type;
import com.expense.expense_tracker.income.IncomeResponse;
import com.expense.expense_tracker.user.User;
import com.expense.expense_tracker.user.UserRepository;
import jakarta.persistence.Entity;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public void createDefaultCategories(User user) {

        // Define mappings for income and expense categories with corresponding icons and colors
        Map<String, String> incomeCategories = Map.of(
                "Salary", "wallet",
                "Business", "creditcard",
                "Investments", "linechart",
                "Gift", "gift",
                "Interest", "bank"
        );

        Map<String, String> expenseCategories = Map.of(
                "Groceries", "shoppingcart",
                "Rent", "home",
                "Utilities", "bulb1",
                "Entertainment", "videocamera",
                "Transport", "car"
        );

        // Define color mappings for categories (optional if you want specific colors per category)
        Map<String, String> categoryColors = Map.of(
                "Salary", "#FF5733",
                "Business", "#33FF57",
                "Investments", "#5733FF",
                "Gift", "#F0A500",
                "Interest", "#0096FF",
                "Groceries", "#FF5733",
                "Rent", "#33FF57",
                "Utilities", "#5733FF",
                "Entertainment", "#F0A500",
                "Transport", "#0096FF"
        );

        // Create income categories
        incomeCategories.forEach((name, icon) -> {
            Category category = new Category();
            category.setName(name);
            category.setType(Type.INCOME);
            category.setIcon(icon); // Set the specific icon
            category.setColor(categoryColors.get(name)); // Set the specific color
            category.setUser(user); // Set the user who owns the category
            categoryRepository.save(category);
        });

        // Create expense categories
        expenseCategories.forEach((name, icon) -> {
            Category category = new Category();
            category.setName(name);
            category.setType(Type.EXPENSE);
            category.setIcon(icon); // Set the specific icon
            category.setColor(categoryColors.get(name)); // Set the specific color
            category.setUser(user); // Set the user who owns the category
            categoryRepository.save(category);
        });

    }

    public CategoryResponse addCategory(CategoryRequest categoryRequest){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        Category category = categoryRepository.save(Category
                .builder()
                .icon(categoryRequest.getIcon())
                .type(categoryRequest.getType())
                .name(categoryRequest.getName())
                        .color(categoryRequest.getColor())
                .description(categoryRequest.getDescription())
                .user(user).build()
        );

        return CategoryResponse.builder()
                .id(category.getId())
                .type(category.getType())
                .name(category.getName())
                .color(category.getColor())
                .description(category.getDescription())
                .icon(category.getIcon())
                .userId(category.getUser().getId())
                .build();
    }

    public List<CategoryResponse> getAllCategories(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
        return categoryRepository.findByUser(user).stream().map(category -> new CategoryResponse(
                        category.getId(),
                        category.getType(),
                        category.getName(),
                        category.getDescription(),
                        category.getIcon(),
                        category.getColor(),
                        category.getUser().getId()
                ))
                .toList();
    }

    public List<Category> getAll(User user){
        return categoryRepository.findByUser(user);
    }

    @Transactional
    public void deleteCategory(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        if (!category.getUser().equals(user)) {
            throw new RuntimeException("You do not have permission to delete this category");
        }

        categoryRepository.delete(category);
    }

    public CategoryResponse editCategory(Long categoryId, CategoryRequest categoryRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        if (!category.getUser().equals(user)) {
            throw new RuntimeException("You do not have permission to edit this category");
        }

        category.setName(categoryRequest.getName());
        category.setType(categoryRequest.getType());
        category.setDescription(categoryRequest.getDescription());
        category.setIcon(categoryRequest.getIcon());
        category.setColor(categoryRequest.getColor());

        Category updatedCategory = categoryRepository.save(category);

        return CategoryResponse.builder()
                .id(updatedCategory.getId())
                .type(updatedCategory.getType())
                .name(updatedCategory.getName())
                .color(updatedCategory.getColor())
                .description(updatedCategory.getDescription())
                .icon(updatedCategory.getIcon())
                .userId(updatedCategory.getUser().getId())
                .build();
    }

}
