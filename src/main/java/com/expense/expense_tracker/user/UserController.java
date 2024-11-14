package com.expense.expense_tracker.user;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadDisplayPicture(@RequestParam("file") MultipartFile file) {
        Map<String, String> response = new HashMap<>();
        try {
            String imageUrl = userService.uploadDisplayPicture(file);
            response.put("imageUrl", imageUrl);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", "Failed to upload file: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/send-verify-email")
    public ResponseEntity<?> sendVerifyEmail() {
        try {
            UserResponse response = userService.sendVerifyEmail();
            return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, "application/json").body(response);
        } catch (IllegalArgumentException | UsernameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }


    @PostMapping("/update-details")
    public ResponseEntity<?> updateUserDetails(@RequestBody UserRequest userRequest) {
        try {
            UserResponse response = userService.updateUserDetails(userRequest);
            if (response.getSuccess()) {
                return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, "application/json").body(response);
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response.getMessage());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to update user details: " + e.getMessage());
        }
    }

    @GetMapping("/get-details")
    public ResponseEntity<?> getUserDetails(){
        UserResponse userResponse = userService.getUserDetails();
        if(userResponse.getSuccess()){
            return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, "application/json").body(userResponse);
        }else{
            return ResponseEntity.badRequest().header(HttpHeaders.CONTENT_TYPE, "application/json").body(userResponse);
        }
    }
}
