package com.hmms.controller;

import com.hmms.model.User;
import com.hmms.repository.RangeRepository;
import com.hmms.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
public class UserProfileController {

    @Autowired private UserRepository userRepo;
    @Autowired private RangeRepository rangeRepo;
    @Autowired private PasswordEncoder passwordEncoder;

    private Long getUserId(Authentication auth) {
        return Long.parseLong(auth.getName());
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication auth) {
        Long userId = getUserId(auth);
        Optional<User> userOpt = userRepo.findById(userId);
        if (userOpt.isEmpty()) return ResponseEntity.notFound().build();
        User user = userOpt.get();
        user.setPassword(null);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, String> body, Authentication auth) {
        Long userId = getUserId(auth);
        Optional<User> userOpt = userRepo.findById(userId);
        if (userOpt.isEmpty()) return ResponseEntity.notFound().build();
        User user = userOpt.get();
        if (body.containsKey("fullName")) user.setFullName(body.get("fullName"));
        if (body.containsKey("email")) user.setEmail(body.get("email"));
        if (body.containsKey("mobileNumber")) user.setMobileNumber(Long.parseLong(body.get("mobileNumber")));
        userRepo.save(user);
        return ResponseEntity.ok(Map.of("success", true, "message", "Profile updated successfully"));
    }

    // Read-only view of the health testing ranges for logged-in users.
    // Editing ranges stays under /api/admin/ranges (admin only).
    @GetMapping("/ranges")
    public ResponseEntity<?> getRanges() {
        return ResponseEntity.ok(rangeRepo.findAll());
    }

    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> body, Authentication auth) {
        Long userId = getUserId(auth);
        Optional<User> userOpt = userRepo.findById(userId);
        if (userOpt.isEmpty()) return ResponseEntity.notFound().build();
        User user = userOpt.get();
        String currentPass = body.get("currentPassword");
        String newPass = body.get("newPassword");
        if (!passwordEncoder.matches(currentPass, user.getPassword())) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Current password is incorrect"));
        }
        user.setPassword(passwordEncoder.encode(newPass));
        userRepo.save(user);
        return ResponseEntity.ok(Map.of("success", true, "message", "Password changed successfully"));
    }
}
