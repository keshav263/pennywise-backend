package com.expense.expense_tracker.auth;

import com.expense.expense_tracker.category.CategoryRepository;
import com.expense.expense_tracker.category.CategoryService;
import com.expense.expense_tracker.config.JwtService;
import com.expense.expense_tracker.email.EmailService;
import com.expense.expense_tracker.expense.ExpenseRepository;
import com.expense.expense_tracker.income.IncomeRepository;
import com.expense.expense_tracker.user.Role;
import com.expense.expense_tracker.user.User;
import com.expense.expense_tracker.user.UserRepository;
import com.expense.expense_tracker.user.account.AccountRepository;
import com.expense.expense_tracker.user.account.AccountService;
import com.expense.expense_tracker.user.budget.BudgetRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.concurrent.Future;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository repository;
    private final CategoryRepository categoryRepository;
    private final AccountRepository accountRepository;
    private final BudgetRepository budgetRepository;
    private final IncomeRepository incomeRepository;
    private final ExpenseRepository expenseRepository;



    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final AuthenticationManager authenticationManager;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private JavaMailSender mailSender;



    public void verifyEmail(String token) {
        String email = jwtService.extractUsername(token);

        if (email == null) {
            throw new IllegalArgumentException("Invalid or expired token.");
        }

        User user = repository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        user.setEmailVerified(true); // Set email as verified
        repository.save(user);
    }

    @Transactional
    public void deleteAccount(String token){
        String email = jwtService.extractUsername(token);

        if (email == null) {
            throw new IllegalArgumentException("Invalid or expired token.");
        }

        User user = repository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        expenseRepository.deleteAllByUser(user);
        incomeRepository.deleteAllByUser(user);
        budgetRepository.deleteAllByUser(user);
        accountRepository.deleteAllByUser(user);
        categoryRepository.deleteAllByUser(user);
        repository.delete(user);
    }

    public void generateDeleteToken(String email){
        User user = repository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        var jwtToken = jwtService.generateToken(user);
        String resetUrl = "https://www.arctiqlabs.in/pennywise/delete-account?qa=" + jwtToken;
        emailService.sendDeletionEmail(user.getEmail(), user.getFirstName(), resetUrl);
    }

    public void generateResetToken(String email) {
        User user = repository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        var jwtToken = jwtService.generateToken(user);
        String resetUrl = "https://www.arctiqlabs.in/pennywise/reset-password?qa=" + jwtToken;
        emailService.sendEmail(user.getEmail(), user.getFirstName(), resetUrl);
    }

    public void resetPassword(String token, String password){
        String email = jwtService.extractUsername(token);

        if (email == null) {
            throw new IllegalArgumentException("Invalid or expired token.");
        }

        User user = repository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        user.setPassword(passwordEncoder.encode(password));
        repository.save(user);
    }


    public AuthenticationResponse register(RegisterRequest request){
        if(repository.findByEmail(request.getEmail()).isPresent()){
            return AuthenticationResponse.builder().token("").message("Email is already in use").build();
        }
        var user= User.builder().firstName(request.getFirstName()).lastName((request.getLastName())).email(request.getEmail()).password(passwordEncoder.encode(request.getPassword())).role(Role.USER).emailVerified(false).build();
        repository.save(user);
        var jwtToken = jwtService.generateToken(user);

        // create categories and a default cash account
        categoryService.createDefaultCategories(user);

        accountService.createDefaultCashAccount(user);

        String verificationUrl = "https://www.arctiqlabs.in/pennywise/verify-email?qa=" + jwtToken;
        emailService.sendVerificationEmail(user.getEmail(), user.getFirstName(), verificationUrl);

        return AuthenticationResponse.builder().token(jwtToken).message("Signed up successfully").build();
    }

    public AuthenticationResponse authenticate(RegisterRequest request){
        if(repository.findByEmail(request.getEmail()).isEmpty()) {
            return AuthenticationResponse.builder().token("").message("Email or password is incorrect").build();
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (BadCredentialsException e) {
            return AuthenticationResponse.builder()
                    .token("")
                    .message("Email or password is incorrect.")
                    .build();
        }

        var user=repository.findByEmail(request.getEmail()).orElseThrow();
        var jwtToken = jwtService.generateToken(user);

        if(!user.isEmailVerified()){
            String verificationUrl = "https://www.arctiqlabs.in/pennywise/verify-email?qa=" + jwtToken;
            emailService.sendVerificationEmail(user.getEmail(), user.getFirstName(), verificationUrl);
        }

        return AuthenticationResponse.builder().token(jwtToken).message("Logged in successfully").build();
    }
}
