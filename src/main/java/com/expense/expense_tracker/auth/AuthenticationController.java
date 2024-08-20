package com.expense.expense_tracker.auth;


import jdk.jfr.ContentType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;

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
