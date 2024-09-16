package com.expense.expense_tracker.auth;

import com.expense.expense_tracker.category.CategoryService;
import com.expense.expense_tracker.config.JwtService;
import com.expense.expense_tracker.user.Role;
import com.expense.expense_tracker.user.User;
import com.expense.expense_tracker.user.UserRepository;
import com.expense.expense_tracker.user.account.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private AccountService accountService;

    public AuthenticationResponse register(RegisterRequest request){
        if(repository.findByEmail(request.getEmail()).isPresent()){
            return AuthenticationResponse.builder().token("").message("Email is already in use").build();
        }
        var user= User.builder().firstName(request.getFirstName()).lastName((request.getLastName())).email(request.getEmail()).password(passwordEncoder.encode(request.getPassword())).role(Role.USER).build();
        repository.save(user);
        var jwtToken = jwtService.generateToken(user);

        // create categories and a default cash account
        categoryService.createDefaultCategories(user);

        accountService.createDefaultCashAccount(user);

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
        return AuthenticationResponse.builder().token(jwtToken).message("Logged in successfully").build();
    }
}
