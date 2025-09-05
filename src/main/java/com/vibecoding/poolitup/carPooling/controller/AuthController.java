package com.vibecoding.poolitup.carPooling.controller;

import com.vibecoding.poolitup.carPooling.model.User;
import com.vibecoding.poolitup.carPooling.model.UserRole;
import com.vibecoding.poolitup.carPooling.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    // Show login page
    @GetMapping("/login")
    public String showLoginForm() {
        return "auth/login";
    }
    
    // Show signup page
    @GetMapping("/signup")
    public String showSignupForm(Model model) {
        model.addAttribute("userRoles", UserRole.values());
        return "auth/signup";
    }
    
    // Handle signup form submission
    @PostMapping("/signup")
    public String processSignup(@RequestParam String username,
                               @RequestParam String email,
                               @RequestParam String password,
                               @RequestParam String confirmPassword,
                               @RequestParam String fullName,
                               @RequestParam String phoneNumber,
                               @RequestParam UserRole userRole,
                               Model model) {
        
        // Validate password confirmation
        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match");
            model.addAttribute("userRoles", UserRole.values());
            return "auth/signup";
        }
        
        try {
            User user = userService.registerUser(username, email, password, fullName, userRole);
            if (phoneNumber != null && !phoneNumber.trim().isEmpty()) {
                user.setPhoneNumber(phoneNumber);
            }
            
            model.addAttribute("success", "Account created successfully! Please log in.");
            return "auth/login";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("userRoles", UserRole.values());
            return "auth/signup";
        }
    }
    
    // Default redirect after login
    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }
    
    // Dashboard (temporary placeholder)
    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard/index";
    }

    // Get current authenticated user info (REST endpoint)
    @GetMapping("/auth/current-user")
    @ResponseBody
    public ResponseEntity<User> getCurrentUser(Authentication authentication) {
        try {
            if (authentication == null) {
                return ResponseEntity.status(401).build();
            }
            
            String username = authentication.getName();
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isPresent()) {
                return ResponseEntity.ok(userOpt.get());
            } else {
                return ResponseEntity.status(404).build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }
} 