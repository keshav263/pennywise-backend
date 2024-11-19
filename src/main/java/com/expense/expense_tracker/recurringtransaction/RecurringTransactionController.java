package com.expense.expense_tracker.recurringtransaction;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/recurring-expense")
public class RecurringTransactionController {

    @Autowired
    private RecurringTransactionService recurringTransactionService;

    @PostMapping
    public ResponseEntity<?> createRecurringExpense(@RequestBody RecurringTransactionDTO recurringExpenseDTO) {
        RecurringTransactionDTO recurringExpenses = recurringTransactionService.createRecurringExpense(recurringExpenseDTO);
        return ResponseEntity.ok(recurringExpenses);
    }

    @GetMapping
    public ResponseEntity<?> getAllRecurringExpense(){
        List<RecurringTransactionDTO> recurringExpenses = recurringTransactionService.getAllRecurringExpensesForUser();
        return ResponseEntity.ok(recurringExpenses);
    }

    @PutMapping("{id}")
    public ResponseEntity<?> editRecurringExpense(@RequestBody RecurringTransactionDTO recurringExpense, @PathVariable Long id){
        RecurringTransactionDTO expense=recurringTransactionService.editRecurringExpense(id,recurringExpense);
        return ResponseEntity.ok(expense);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<?> deleteRecurringExpense(@PathVariable Long id){
        recurringTransactionService.deleteRecurringExpense(id);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"Recurring expense deleted successfully.\"}");
    }


}
