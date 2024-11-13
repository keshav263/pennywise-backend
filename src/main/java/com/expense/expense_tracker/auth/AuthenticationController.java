package com.expense.expense_tracker.auth;


import com.expense.expense_tracker.user.User;
import jdk.jfr.ContentType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping("/request-delete")
    public ResponseEntity<String> requestDelete(@RequestParam String email){
        authenticationService.generateDeleteToken(email);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, "application/json")
                .body("Account deletion email sent if email is registered.");
    }

    @PostMapping("/delete-account")
    public ResponseEntity<?> deleteAccount(@RequestParam String token) {
        authenticationService.deleteAccount(token);
        return ResponseEntity.ok("Account has been successfully deleted.");
    }

    @PostMapping("/verify-email")
    public ResponseEntity<String> verifyEmail(@RequestParam("qa") String token) {
        try {
            authenticationService.verifyEmail(token);
            return ResponseEntity.ok("Email verified successfully!");
        } catch (IllegalArgumentException | UsernameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }


    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@RequestParam String email) {
        authenticationService.generateResetToken(email);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Password reset email sent if email is registered.");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, "application/json")
                .body(response);
    }


    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
        authenticationService.resetPassword(request.getToken(), request.getPassword());

        Map<String, String> response = new HashMap<>();
        response.put("message", "Password has been successfully reset.");

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody RegisterRequest request
    ){
        if (request.getEmail() == null || request.getEmail().isEmpty()) {
            return ResponseEntity.badRequest().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"Email is missing.\"}");
        }
        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            return ResponseEntity.badRequest().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"Password is missing.\"}");
        }
        if (request.getFirstName() == null || request.getFirstName().isEmpty()) {
            return ResponseEntity.badRequest().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"First Name is missing.\"}");
        }
        if (request.getLastName() == null || request.getLastName().isEmpty()) {
            return ResponseEntity.badRequest().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"Last Name is missing.\"}");
        }

        AuthenticationResponse response = authenticationService.register(request);
        if (response.getToken().isEmpty()) {
            return ResponseEntity.badRequest()
                    .header(HttpHeaders.CONTENT_TYPE, "application/json")
                    .body(response);
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticate(
            @RequestBody RegisterRequest request
    ) {
        if (request.getEmail() == null || request.getEmail().isEmpty()) {
            return ResponseEntity.badRequest().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"Email or password is incorrect.\"}");
        }
        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            return ResponseEntity.badRequest().header(HttpHeaders.CONTENT_TYPE,"application/json").body("{\"message\": \"Email or password is incorrect.\"}");
        }

        AuthenticationResponse response = authenticationService.authenticate(request);
        if (response.getToken().isEmpty()) {
            return ResponseEntity.badRequest()
                    .header(HttpHeaders.CONTENT_TYPE, "application/json")
                    .body(response);
        }

        return ResponseEntity.ok(response);
    }
}
