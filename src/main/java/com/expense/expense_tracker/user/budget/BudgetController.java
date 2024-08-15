package com.expense.expense_tracker.user.budget;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/user/budgets")
@RequiredArgsConstructor
public class BudgetController {
    private final BudgetService budgetService;

    @PostMapping
    public ResponseEntity<?> createBudget(@RequestBody BudgetRequest budgetRequest) {
        BudgetResponse budgetResponse = budgetService.createBudget(budgetRequest);
        Map<String, BudgetResponse> response = new HashMap<>();
        response.put("budget", budgetResponse);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, "application/json").body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBudgetForMonth(@PathVariable Long id) {
        BudgetResponse budgetResponse = budgetService.getBudgetForMonth(id);
        Map<String, BudgetResponse> response = new HashMap<>();
        response.put("budget", budgetResponse);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, "application/json").body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateBudget(@PathVariable Long id,@RequestBody BudgetRequest budgetRequest) {
        BudgetResponse budgetResponse = budgetService.updateBudget(id, budgetRequest);
        Map<String, BudgetResponse> response = new HashMap<>();
        response.put("budget", budgetResponse);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, "application/json").body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBudget(@PathVariable Long id) {
        budgetService.deleteBudget(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Budget deleted successfully");
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, "application/json").body(response);
    }

    @GetMapping
    public ResponseEntity<?> getAllBudgets() {
        List<BudgetResponse> budgetResponses = budgetService.getAllBudgets();
        Map<String, List<BudgetResponse>> response = new HashMap<>();
        response.put("budgets", budgetResponses);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, "application/json").body(response);
    }
}
