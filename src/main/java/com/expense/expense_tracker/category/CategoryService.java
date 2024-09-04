package com.expense.expense_tracker.category;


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

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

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
