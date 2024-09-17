package com.expense.expense_tracker.user.account;

import com.expense.expense_tracker.income.IncomeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/user/accounts")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<?> createAccount(@RequestBody AccountRequest accountRequest) {
        AccountResponse accountResponse = accountService.createAccount(accountRequest);
        Map<String, AccountResponse> response = new HashMap<>();
        response.put("account", accountResponse);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, "application/json").body(response);
    }

    @GetMapping
    public ResponseEntity<?> getAllAccounts() {
        List<AccountResponse> allAccounts = accountService.getAllAccounts();
        Map<String, List<AccountResponse>> response = new HashMap<>();
        response.put("allAccounts", allAccounts);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, "application/json").body(response);
    }


    @GetMapping("/{id}")
    public ResponseEntity<?> getAccountTransactions(@PathVariable Long id){
        List<IncomeResponse> allIncomes = accountService.getAllTransactionsForAccount(id);
        Map<String, List<IncomeResponse>> response = new HashMap<>();
        response.put("allTransactions", allIncomes);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, "application/json").body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAccount(@PathVariable Long id, @RequestBody AccountRequest accountRequest) {
        AccountResponse accountResponse = accountService.updateAccount(id, accountRequest);
        Map<String, AccountResponse> response = new HashMap<>();
        response.put("account", accountResponse);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, "application/json").body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"Account deleted successfully.\"}");
    }

}
