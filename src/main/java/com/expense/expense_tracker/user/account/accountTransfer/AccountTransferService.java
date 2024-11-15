package com.expense.expense_tracker.user.account.accountTransfer;

import com.expense.expense_tracker.dto.StandardResponse;
import com.expense.expense_tracker.user.User;
import com.expense.expense_tracker.user.UserRepository;
import com.expense.expense_tracker.user.account.Account;
import com.expense.expense_tracker.user.account.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AccountTransferService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountTransferRepository accountTransferRepository;


    public List<AccountTransferResponse> getAllTransfers(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return accountTransferRepository.findByUserId(user.getId())
                .stream()
                .map(transfer -> new AccountTransferResponse(
                        transfer.getId(),
                        transfer.getFromAccount().getId(),
                        transfer.getToAccount().getId(),
                        transfer.getAmount(),
                        transfer.getDate(),
                        transfer.getNotes()
                ))
                .collect(Collectors.toList());
    }

    public Object transferBalance(AccountTransferRequest transferRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));


        Optional<Account> fromAccount = accountRepository.findById(transferRequest.getFromAccountId());

        if(fromAccount.isEmpty()){
            return StandardResponse.builder().message("Account not found").success(false).build();
        }

        Optional<Account> toAccount = accountRepository.findById(transferRequest.getToAccountId());

        if(toAccount.isEmpty()){
            return StandardResponse.builder().message("Account not found").success(false).build();
        }

        Account fromAcc = fromAccount.get();
        Account toAcc = toAccount.get();

        if (fromAcc.getBalance() < transferRequest.getAmount()) {
            return StandardResponse.builder().message("Not enough amount").success(false).build();
        }

        fromAcc.setBalance(fromAcc.getBalance() - transferRequest.getAmount());
        toAcc.setBalance(toAcc.getBalance() + transferRequest.getAmount());

        accountRepository.saveAll(List.of(fromAcc,toAcc));

        AccountTransfer transfer = AccountTransfer.builder()
                .fromAccount(fromAcc)
                .toAccount(toAcc)
                .amount(transferRequest.getAmount())
                .date(new Date())
                .notes(transferRequest.getNotes())
                .user(user)
                .build();

        accountTransferRepository.save(transfer);

        return AccountTransferResponse.builder()
                .fromAccountId(fromAcc.getId())
                .toAccountId(toAcc.getId())
                .amount(transfer.getAmount())
                .id(transfer.getId())
                .date(transfer.getDate())
                .notes(transfer.getNotes())
                .build();

    }


}
