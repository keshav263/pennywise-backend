package com.expense.expense_tracker.expense;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/expense")
@RequiredArgsConstructor
public class ExpenseController {
    private final ExpenseService expenseService;
    @PostMapping
    public ResponseEntity<?> createExpense(@RequestBody ExpenseRequest expenseRequest){
        if (expenseRequest.getAmount() == null || expenseRequest.getAmount()<=0) {
            return ResponseEntity.badRequest().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"Amount is missing.\"}");
        }

        if (expenseRequest.getCategory() == null) {
            return ResponseEntity.badRequest().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"Category is missing.\"}");
        }

        if (expenseRequest.getDate() == null) {
            return ResponseEntity.badRequest()
                    .header(HttpHeaders.CONTENT_TYPE, "application/json")
                    .body(Map.of("message", "Date is missing."));
        }

        // Validate user ID
        if (expenseRequest.getUserId() == null) {
            return ResponseEntity.badRequest()
                    .header(HttpHeaders.CONTENT_TYPE, "application/json")
                    .body(Map.of("message", "User ID is missing."));
        }


        Expense newExpense = expenseService.createExpense(expenseRequest);
        return ResponseEntity.ok(newExpense);

    }


    @GetMapping
    public ResponseEntity<List<ExpenseResponse>> getAllExpenses(){
        List<ExpenseResponse> allExpenses=expenseService.getAllExpenses();
        return ResponseEntity.ok(allExpenses);
    }

}
