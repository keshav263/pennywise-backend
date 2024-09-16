package com.expense.expense_tracker.user.account;

import com.expense.expense_tracker.user.User;
import com.expense.expense_tracker.user.UserRepository;
import jakarta.persistence.Entity;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    // Create a default "Cash" account during user registration
    public void createDefaultCashAccount(User user) {
        Account cashAccount = Account.builder()
                .name("Cash")
                .balance(0L)  // Default balance for cash account
                .linkedPaymentModes(null)  // Assuming PaymentMode is an enum
                .user(user)
                .build();

        accountRepository.save(cashAccount);
    }

    public AccountResponse createAccount(AccountRequest accountRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Account account = accountRepository.save(Account.builder()
                .name(accountRequest.getName())
                .balance(accountRequest.getBalance())
                .linkedPaymentModes(accountRequest.getLinkedPaymentModes())
                .user(user)
                .build());

        return AccountResponse.builder()
                .id(account.getId())
                .name(account.getName())
                .balance(account.getBalance())
                .linkedPaymentModes(account.getLinkedPaymentModes())
                .userId(account.getUser().getId())
                .build();
    }

    public List<AccountResponse> getAllAccounts() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return accountRepository.findByUserId(user.getId()).stream()
                .map(account -> AccountResponse.builder()
                        .id(account.getId())
                        .name(account.getName())
                        .balance(account.getBalance())
                        .linkedPaymentModes(account.getLinkedPaymentModes())
                        .userId(account.getUser().getId())
                        .build())
                .toList();
    }

    public AccountResponse updateAccount(Long accountId, AccountRequest accountRequest) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setName(accountRequest.getName());
        account.setBalance(accountRequest.getBalance());
        account.setLinkedPaymentModes(accountRequest.getLinkedPaymentModes());

        account = accountRepository.save(account);

        return AccountResponse.builder()
                .id(account.getId())
                .name(account.getName())
                .balance(account.getBalance())
                .linkedPaymentModes(account.getLinkedPaymentModes())
                .userId(account.getUser().getId())
                .build();
    }

    public void deleteAccount(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        accountRepository.delete(account);
    }


}
