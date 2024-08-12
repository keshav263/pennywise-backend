package com.expense.expense_tracker.income;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/income")
@RequiredArgsConstructor
public class IncomeController {

    private final IncomeService incomeService;

    @PostMapping
    public ResponseEntity<?> createIncome(@RequestBody IncomeRequest incomeRequest) {
        if (incomeRequest.getAmount() == null || incomeRequest.getAmount() <= 0) {
            return ResponseEntity.badRequest()
                    .header(HttpHeaders.CONTENT_TYPE, "application/json")
                    .body("{\"message\": \"Amount is missing or invalid.\"}");
        }

        if (incomeRequest.getCategory() == null) {
            return ResponseEntity.badRequest()
                    .header(HttpHeaders.CONTENT_TYPE, "application/json")
                    .body("{\"message\": \"Category is missing.\"}");
        }

        if (incomeRequest.getDate() == null) {
            return ResponseEntity.badRequest()
                    .header(HttpHeaders.CONTENT_TYPE, "application/json")
                    .body("{\"message\": \"Date is missing.\"}");
        }

        if (incomeRequest.getAccountType() == null) {
            return ResponseEntity.badRequest()
                    .header(HttpHeaders.CONTENT_TYPE, "application/json")
                    .body("{\"message\": \"Account type is missing.\"}");
        }

        Income newIncome = incomeService.createIncome(incomeRequest);
        return ResponseEntity.ok(newIncome);
    }

    @GetMapping
    public ResponseEntity<?> getAllIncomes(){
        List<IncomeResponse> allIncomes = incomeService.getAllIncomes();
        return ResponseEntity.ok(allIncomes);
    }

    @PutMapping("{id}")
    public ResponseEntity<?> editIncome(@RequestBody IncomeRequest incomeRequest, @PathVariable Long id){
        Income income=incomeService.editIncome(incomeRequest,id);
        return ResponseEntity.ok(income);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<?> editIncome(@PathVariable Long id){
        incomeService.deleteIncome(id);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"Income deleted successfully.\"}");
    }
}
