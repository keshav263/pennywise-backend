package com.expense.expense_tracker.recurringexpense;

import com.expense.expense_tracker.income.IncomeRequest;
import com.expense.expense_tracker.income.IncomeResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/recurring-expense")
public class RecurringExpenseController {

    @Autowired
    private RecurringExpenseService recurringExpenseService;

    @PostMapping
    public ResponseEntity<?> createRecurringExpense(@RequestBody RecurringExpenseDTO recurringExpenseDTO) {
        RecurringExpenseDTO recurringExpenses = recurringExpenseService.createRecurringExpense(recurringExpenseDTO);
        return ResponseEntity.ok(recurringExpenses);
    }

    @GetMapping
    public ResponseEntity<?> getAllRecurringExpense(){
        List<RecurringExpenseDTO> recurringExpenses = recurringExpenseService.getAllRecurringExpensesForUser();
        return ResponseEntity.ok(recurringExpenses);
    }

    @PutMapping("{id}")
    public ResponseEntity<?> editRecurringExpense(@RequestBody RecurringExpenseDTO recurringExpense, @PathVariable Long id){
        RecurringExpenseDTO expense=recurringExpenseService.editRecurringExpense(id,recurringExpense);
        return ResponseEntity.ok(expense);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<?> deleteRecurringExpense(@PathVariable Long id){
        recurringExpenseService.deleteRecurringExpense(id);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"Recurring expense deleted successfully.\"}");
    }


}
