package com.expense.expense_tracker.expense;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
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

        if (expenseRequest.getCategoryId() == null) {
            return ResponseEntity.badRequest().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"Category is missing.\"}");
        }

        if (expenseRequest.getAccountType() == null) {
            return ResponseEntity.badRequest().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"Account type is missing.\"}");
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


        ExpenseResponse newExpense = expenseService.createExpense(expenseRequest);
        return ResponseEntity.ok(newExpense);

    }


    @GetMapping
    public ResponseEntity<List<ExpenseResponse>> getAllExpenses(){
        List<ExpenseResponse> allExpenses=expenseService.getAllExpenses();
        return ResponseEntity.ok(allExpenses);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editExpense(@PathVariable Long id, @RequestBody ExpenseRequest expenseRequest){
        if (expenseRequest.getAmount() == null || expenseRequest.getAmount()<=0) {
            return ResponseEntity.badRequest().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"Amount is missing.\"}");
        }

        if (expenseRequest.getCategoryId() == null) {
            return ResponseEntity.badRequest().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"Category is missing.\"}");
        }

        if (expenseRequest.getAccountType() == null) {
            return ResponseEntity.badRequest().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"Account type is missing.\"}");
        }

        if (expenseRequest.getDate() == null) {
            return ResponseEntity.badRequest()
                    .header(HttpHeaders.CONTENT_TYPE, "application/json")
                    .body(Map.of("message", "Date is missing."));
        }
        ExpenseResponse newExpense = expenseService.editExpense(id,expenseRequest);
        return ResponseEntity.ok(newExpense);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteExpense(@PathVariable Long id){
        if(id==null || id<=0){
            return ResponseEntity.badRequest().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"Id is missing.\"}");
        }
        expenseService.deleteExpense(id);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"Expense deleted successfully.\"}");
    }

    @GetMapping("/totals")
    public ResponseEntity<?> totalIncome(){
        Long expense=expenseService.getTotalExpense();
        Map<String, Long> response = new HashMap<>();
        response.put("totalExpense", expense);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"application/json").body(response);

    }

    @GetMapping("/totals-cash")
    public ResponseEntity<?> totalIncomeByCash(){
        Long expense=expenseService.getTotalExpenseCash();
        Map<String, Long> response = new HashMap<>();
        response.put("totalExpense", expense);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"application/json").body(response);

    }

    @GetMapping("/totals-card")
    public ResponseEntity<?> totalIncomeByCard(){
        Long expense=expenseService.getTotalExpenseCard();
        Map<String, Long> response = new HashMap<>();
        response.put("totalExpense", expense);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"application/json").body(response);

    }

    @GetMapping("/totals-account")
    public ResponseEntity<?> totalIncomeByAccount(){
        Long expense=expenseService.getTotalExpenseAccount();
        Map<String, Long> response = new HashMap<>();
        response.put("totalExpense", expense);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"application/json").body(response);
    }

    @PostMapping("/get-all-expenses-in-range")
    public ResponseEntity<?> getAllExpensesInRange(@RequestBody ExpenseRangeRequest expenseRangeRequest){
        List<ExpenseResponse> allExpenseResponses=expenseService.getAllExpenseInRange(expenseRangeRequest.getStartDate(),expenseRangeRequest.getEndDate());
        Map<String, List<ExpenseResponse>> response = new HashMap<>();
        response.put("allExpenses", allExpenseResponses);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"application/json").body(response);
    }

}
