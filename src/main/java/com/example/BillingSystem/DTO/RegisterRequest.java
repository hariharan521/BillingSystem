package com.example.BillingSystem.DTO;

import com.example.BillingSystem.model.Role;
import lombok.Data;

@Data
public class RegisterRequest {

    private String fullName;
    private String email;
    private String password;
    private String confirmPassword;
    private Role role;

}
