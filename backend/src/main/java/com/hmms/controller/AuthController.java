package com.hmms.controller;

import com.hmms.config.JwtUtil;
import com.hmms.model.Admin;
import com.hmms.model.User;
import com.hmms.repository.AdminRepository;
import com.hmms.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired private UserRepository userRepo;
    @Autowired private AdminRepository adminRepo;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private PasswordEncoder passwordEncoder;

    // ===== USER LOGIN =====
    @PostMapping("/user/login")
    public ResponseEntity<?> userLogin(@RequestBody Map<String, String> body) {
        String emailormob = body.get("emailormob");
        String rawPassword = body.get("password");

        Optional<User> userOpt;
        try {
            Long mobile = Long.parseLong(emailormob);
            userOpt = userRepo.findByMobileNumber(mobile);
        } catch (NumberFormatException e) {
            userOpt = userRepo.findByEmail(emailormob);
        }

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Invalid credentials"));
        }

        User user = userOpt.get();
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Invalid credentials"));
        }

        String token = jwtUtil.generateToken(user.getId().toString(), "USER");
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("token", token);
        response.put("userId", user.getId());
        response.put("fullName", user.getFullName());
        response.put("email", user.getEmail());
        return ResponseEntity.ok(response);
    }

    // ===== USER REGISTER =====
    @PostMapping("/user/register")
    public ResponseEntity<?> userRegister(@RequestBody Map<String, String> body) {
        String fullName = body.get("fullName");
        String mobile = body.get("mobileNumber");
        String email = body.get("email");
        String password = body.get("password");

        if (userRepo.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Email already exists"));
        }
        try {
            Long mobileNum = Long.parseLong(mobile);
            if (userRepo.existsByMobileNumber(mobileNum)) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Mobile number already exists"));
            }
            User user = new User();
            user.setFullName(fullName);
            user.setMobileNumber(mobileNum);
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(password));
            userRepo.save(user);
            return ResponseEntity.ok(Map.of("success", true, "message", "Registration successful"));
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Invalid mobile number"));
        }
    }

    // ===== ADMIN LOGIN =====
    @PostMapping("/admin/login")
    public ResponseEntity<?> adminLogin(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String rawPassword = body.get("password");

        Optional<Admin> adminOpt = adminRepo.findByUserName(username);
        if (adminOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Invalid credentials"));
        }

        Admin admin = adminOpt.get();
        if (!passwordEncoder.matches(rawPassword, admin.getPassword())) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Invalid credentials"));
        }

        String token = jwtUtil.generateToken(admin.getId().toString(), "ADMIN");
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("token", token);
        response.put("adminId", admin.getId());
        response.put("adminName", admin.getAdminName());
        response.put("userName", admin.getUserName());
        return ResponseEntity.ok(response);
    }

    // ===== CHECK EMAIL AVAILABILITY =====
    @GetMapping("/check-email")
    public ResponseEntity<?> checkEmail(@RequestParam String email) {
        boolean exists = userRepo.existsByEmail(email);
        return ResponseEntity.ok(Map.of("available", !exists,
            "message", exists ? "Email already registered" : "Email is available"));
    }

    // ===== CHECK MOBILE AVAILABILITY =====
    @GetMapping("/check-mobile")
    public ResponseEntity<?> checkMobile(@RequestParam String mobile) {
        try {
            Long mobileNum = Long.parseLong(mobile);
            boolean exists = userRepo.existsByMobileNumber(mobileNum);
            return ResponseEntity.ok(Map.of("available", !exists,
                "message", exists ? "Mobile already registered" : "Mobile is available"));
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().body(Map.of("available", false, "message", "Invalid mobile number"));
        }
    }
}
