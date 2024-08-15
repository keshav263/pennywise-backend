package com.expense.expense_tracker.income;

import com.expense.expense_tracker.expense.ExpenseRangeRequest;
import com.expense.expense_tracker.expense.ExpenseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

        if (incomeRequest.getCategoryId() == null) {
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

        IncomeResponse newIncome = incomeService.createIncome(incomeRequest);
        return ResponseEntity.ok(newIncome);
    }

    @GetMapping
    public ResponseEntity<?> getAllIncomes(){
        List<IncomeResponse> allIncomes = incomeService.getAllIncomes();
        return ResponseEntity.ok(allIncomes);
    }

    @PutMapping("{id}")
    public ResponseEntity<?> editIncome(@RequestBody IncomeRequest incomeRequest, @PathVariable Long id){
        IncomeResponse income=incomeService.editIncome(incomeRequest,id);
        return ResponseEntity.ok(income);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<?> deleteIncome(@PathVariable Long id){
        incomeService.deleteIncome(id);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"Income deleted successfully.\"}");
    }

    @GetMapping("/totals")
    public ResponseEntity<?> totalIncome(){
        Long income=incomeService.getTotalIncome();
        Map<String, Long> response = new HashMap<>();
        response.put("totalIncome", income);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"application/json").body(response);

    }

    @GetMapping("/totals-cash")
    public ResponseEntity<?> totalIncomeByCash(){
        Long income=incomeService.getTotalIncomeCash();
        Map<String, Long> response = new HashMap<>();
        response.put("totalIncome", income);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"application/json").body(response);

    }

    @GetMapping("/totals-card")
    public ResponseEntity<?> totalIncomeByCard(){
        Long income=incomeService.getTotalIncomeCard();
        Map<String, Long> response = new HashMap<>();
        response.put("totalIncome", income);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"application/json").body(response);

    }

    @GetMapping("/totals-account")
    public ResponseEntity<?> totalIncomeByAccount(){
        Long income=incomeService.getTotalIncomeAccount();
        Map<String, Long> response = new HashMap<>();
        response.put("totalIncome", income);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"application/json").body(response);
    }

    @PostMapping("/get-all-incomes-in-range")
    public ResponseEntity<?> getAllExpensesInRange(@RequestBody IncomeRangeRequest incomeRangeRequest){
        List<IncomeResponse> allIncomeResponses=incomeService.getAllIncomeInRange(incomeRangeRequest.getStartDate(),incomeRangeRequest.getEndDate());
        Map<String, List<IncomeResponse>> response = new HashMap<>();
        response.put("allIncomes", allIncomeResponses);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"application/json").body(response);
    }
}
