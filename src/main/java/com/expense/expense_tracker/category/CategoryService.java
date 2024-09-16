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
import java.util.Random;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public void createDefaultCategories(User user) {
        List<String> incomeCategoryNames = Arrays.asList("Salary", "Business", "Investments", "Gift", "Interest");
        List<String> expenseCategoryNames = Arrays.asList("Groceries", "Rent", "Utilities", "Entertainment", "Transport");

        // Example icon names and colors from your React Native code.
        List<String> icons = Arrays.asList("shopping-cart", "home", "car", "plane", "food");
        List<String> colors = Arrays.asList("#FF5733", "#33FF57", "#5733FF", "#F0A500", "#0096FF");

        Random random = new Random();

        // Create 5 income categories
        for (int i = 0; i < incomeCategoryNames.size(); i++) {
            Category category = new Category();
            category.setName(incomeCategoryNames.get(i));
            category.setType(Type.INCOME);
            category.setIcon(icons.get(random.nextInt(icons.size()))); // Random icon
            category.setColor(colors.get(random.nextInt(colors.size()))); // Random color
            category.setUser(user); // Set the user who owns the category
            categoryRepository.save(category);
        }

        // Create 5 expense categories
        for (int i = 0; i < expenseCategoryNames.size(); i++) {
            Category category = new Category();
            category.setName(expenseCategoryNames.get(i));
            category.setType(Type.EXPENSE);
            category.setIcon(icons.get(random.nextInt(icons.size()))); // Random icon
            category.setColor(colors.get(random.nextInt(colors.size()))); // Random color
            category.setUser(user); // Set the user who owns the category
            categoryRepository.save(category);
        }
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
