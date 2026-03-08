package com.example.BillingSystem.Controller;

import com.example.BillingSystem.model.User;
import com.example.BillingSystem.DTO.LoginRespones;
import com.example.BillingSystem.DTO.Loginrequest;
import com.example.BillingSystem.DTO.RegisterRequest;
import com.example.BillingSystem.Service.UserService;
import com.example.BillingSystem.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthContoller {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public LoginRespones register(@RequestBody RegisterRequest request){
        return userService.registerAndReturnToken(request);
    }

    @PostMapping("/login")
    public LoginRespones login(@RequestBody Loginrequest request){
        return userService.login(request);
    }

    @GetMapping("/test")
    public String test(){
        return "Access Granted";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userService.getAllUser();
    }

    // ── Admin Reset Password ──
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/reset-password/{userId}")
    public String resetPassword(
            @PathVariable Long userId,
            @RequestParam String newPassword) {
        return userService.adminRestPassword(userId, newPassword);
    }

    // ── Toggle User Active/Inactive ──
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/toggle-status/{userId}")
    public String toggleStatus(@PathVariable Long userId) {
        return userService.toggleUserStatus(userId);
    }

}
