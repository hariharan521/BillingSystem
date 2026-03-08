package com.example.BillingSystem.Service;

import com.example.BillingSystem.DTO.LoginRespones;
import com.example.BillingSystem.DTO.Loginrequest;
import com.example.BillingSystem.DTO.RegisterRequest;
import com.example.BillingSystem.Repository.UserRepository;
import com.example.BillingSystem.Util.JwtService;
import com.example.BillingSystem.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    public User register(RegisterRequest request){

        if(userRepository.existsByEmail(request.getEmail())){
            throw new RuntimeException("Email already exists");
        }

        if(!request.getPassword().equals(request.getConfirmPassword())){
            throw new RuntimeException("Passwords do not match");
        }

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());

        return userRepository.save(user);
    }

    public LoginRespones login(Loginrequest request){
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if(!passwordEncoder.matches(request.getPassword(), user.getPassword())){
            throw new RuntimeException("Invalid password");
        }

        // Convert enum to string for JWT
        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());
        return new LoginRespones(token);
    }

    public LoginRespones registerAndReturnToken(RegisterRequest request){
        User saved = register(request);
        String token = jwtService.generateToken(saved.getEmail(), saved.getRole().name());
        return new LoginRespones(token);
    }

    public List<User> getAllUser(){
        return userRepository.findAll();
    }

    public String adminRestPassword(Long id ,String newPassword){
        User user = userRepository.findById(id).orElseThrow(()-> new RuntimeException("User not Found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return "Password rest successfully for : " + user.getFullName();
    }
    // ── Admin Deactivate User ──
    public String toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setActive(!user.isActive());
        userRepository.save(user);
        return user.isActive() ? "User activated" : "User deactivated";
    }
}