package com.expense.expense_tracker.user.account.accountTransfer;

import com.expense.expense_tracker.dto.StandardResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user/accounts/transfers")
public class AccountTransferController {

    @Autowired
    private AccountTransferService accountTransferService;

    @GetMapping
    public List<AccountTransferResponse> getTransferLogs() {
        return accountTransferService.getAllTransfers();
    }

    @PostMapping
    public ResponseEntity<StandardResponse> transferAmount(@RequestBody AccountTransferRequest accountTransferRequest){
        StandardResponse standardResponse = accountTransferService.transferBalance(accountTransferRequest);

        if(standardResponse.isSuccess()){
            return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"application/json").body(standardResponse);
        }

        return ResponseEntity.badRequest().header(HttpHeaders.CONTENT_TYPE,"application/json").body(standardResponse);


    }


}
