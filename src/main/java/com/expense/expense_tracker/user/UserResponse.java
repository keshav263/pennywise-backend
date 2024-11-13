package com.expense.expense_tracker.user;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {
    private String firstName;
    private String lastName;
    private String email;
    private String displayPicture;
    private Boolean emailVerified;
    private Boolean success;
    private String message;
}
