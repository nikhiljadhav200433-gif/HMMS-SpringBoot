package com.hmms.controller;

import com.hmms.model.Admin;
import com.hmms.model.BloodPressure;
import com.hmms.model.BloodSugar;
import com.hmms.model.BodyTemperature;
import com.hmms.model.Member;
import com.hmms.model.Range;
import com.hmms.model.User;
import com.hmms.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired private AdminRepository adminRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private MemberRepository memberRepo;
    @Autowired private BpRepository bpRepo;
    @Autowired private SugarRepository sugarRepo;
    @Autowired private TempRepository tempRepo;
    @Autowired private RangeRepository rangeRepo;
    @Autowired private PasswordEncoder passwordEncoder;

    private Long getAdminId(Authentication auth) {
        return Long.parseLong(auth.getName());
    }

    // ===== DASHBOARD STATS =====
    @GetMapping("/dashboard/stats")
    public ResponseEntity<?> getDashboardStats(Authentication auth) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepo.count());
        stats.put("totalMembers", memberRepo.count());
        stats.put("totalBp", bpRepo.count());
        stats.put("totalSugar", sugarRepo.count());
        stats.put("totalTemp", tempRepo.count());
        return ResponseEntity.ok(stats);
    }

    // ===== GET ALL REGISTERED USERS =====
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(Authentication auth) {
        List<User> users = userRepo.findAll();
        // Remove passwords before sending
        users.forEach(u -> u.setPassword(null));
        return ResponseEntity.ok(users);
    }

    // ===== RESET A USER'S PASSWORD =====
    // Sets a random temporary password and returns it once, for the admin to pass on.
    @PutMapping("/users/{id}/reset-password")
    public ResponseEntity<?> resetUserPassword(@PathVariable Long id, Authentication auth) {
        Optional<User> userOpt = userRepo.findById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("success", false, "message", "User not found"));
        }
        // No look-alike characters (0/O, 1/l/I), as it may be read out over the phone
        String chars = "ABCDEFGHJKMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
        StringBuilder temporary = new StringBuilder();
        new SecureRandom().ints(12, 0, chars.length()).forEach(i -> temporary.append(chars.charAt(i)));

        User user = userOpt.get();
        user.setPassword(passwordEncoder.encode(temporary));
        userRepo.save(user);
        return ResponseEntity.ok(Map.of("success", true, "temporaryPassword", temporary.toString()));
    }

    // ===== GET ALL MEMBERS (for report dropdown) =====
    @GetMapping("/members")
    public ResponseEntity<?> getAllMembers(Authentication auth) {
        List<Member> members = memberRepo.findAll();
        return ResponseEntity.ok(members);
    }

    // ===== Helper: parse yyyy-MM-dd query params into a LocalDateTime range =====
    private LocalDateTime parseFrom(String fromDate) {
        if (fromDate == null || fromDate.isBlank()) return LocalDateTime.of(2000, 1, 1, 0, 0);
        return LocalDate.parse(fromDate).atStartOfDay();
    }

    private LocalDateTime parseTo(String toDate) {
        if (toDate == null || toDate.isBlank()) return LocalDateTime.now();
        return LocalDate.parse(toDate).atTime(23, 59, 59);
    }

    private String memberName(Long memberId, Map<Long, String> cache) {
        return cache.computeIfAbsent(memberId, id ->
                memberRepo.findById(id).map(Member::getFullName).orElse("Unknown"));
    }

    // ===== BP REPORTS (ALL USERS, with optional member + date filters) =====
    @GetMapping("/reports/bp")
    public ResponseEntity<?> getBpReports(@RequestParam(required = false) Long memberId,
                                           @RequestParam(required = false) String fromDate,
                                           @RequestParam(required = false) String toDate,
                                           Authentication auth) {
        LocalDateTime from = parseFrom(fromDate);
        LocalDateTime to = parseTo(toDate);
        List<BloodPressure> list = (memberId != null)
                ? bpRepo.findByMemberIdAndDateRange(memberId, from, to)
                : bpRepo.findByDateRange(from, to);

        Map<Long, String> nameCache = new HashMap<>();
        List<Map<String, Object>> result = list.stream().map(b -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", b.getId());
            m.put("memberId", b.getMemberId());
            m.put("memberName", memberName(b.getMemberId(), nameCache));
            m.put("sys", b.getSys());
            m.put("dia", b.getDia());
            m.put("pulses", b.getPulses());
            m.put("enterDate", b.getEnterDate());
            return m;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    // ===== SUGAR REPORTS (ALL USERS, with optional member + date filters) =====
    @GetMapping("/reports/sugar")
    public ResponseEntity<?> getSugarReports(@RequestParam(required = false) Long memberId,
                                              @RequestParam(required = false) String fromDate,
                                              @RequestParam(required = false) String toDate,
                                              Authentication auth) {
        LocalDateTime from = parseFrom(fromDate);
        LocalDateTime to = parseTo(toDate);
        List<BloodSugar> list = (memberId != null)
                ? sugarRepo.findByMemberIdAndDateRange(memberId, from, to)
                : sugarRepo.findByDateRange(from, to);

        Map<Long, String> nameCache = new HashMap<>();
        List<Map<String, Object>> result = list.stream().map(s -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", s.getId());
            m.put("memberId", s.getMemberId());
            m.put("memberName", memberName(s.getMemberId(), nameCache));
            m.put("typeoftest", s.getTypeoftest());
            m.put("bloodSugar", s.getBloodSugar());
            m.put("enterDate", s.getEnterDate());
            return m;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    // ===== TEMPERATURE REPORTS (ALL USERS, with optional member + date filters) =====
    @GetMapping("/reports/temp")
    public ResponseEntity<?> getTempReports(@RequestParam(required = false) Long memberId,
                                             @RequestParam(required = false) String fromDate,
                                             @RequestParam(required = false) String toDate,
                                             Authentication auth) {
        LocalDateTime from = parseFrom(fromDate);
        LocalDateTime to = parseTo(toDate);
        List<BodyTemperature> list = (memberId != null)
                ? tempRepo.findByMemberIdAndDateRange(memberId, from, to)
                : tempRepo.findByDateRange(from, to);

        Map<Long, String> nameCache = new HashMap<>();
        List<Map<String, Object>> result = list.stream().map(t -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", t.getId());
            m.put("memberId", t.getMemberId());
            m.put("memberName", memberName(t.getMemberId(), nameCache));
            m.put("bodyTemperature", t.getBodyTemperature());
            m.put("enterDate", t.getEnterDate());
            return m;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    // ===== RANGES =====
    @GetMapping("/ranges")
    public ResponseEntity<?> getAllRanges(Authentication auth) {
        return ResponseEntity.ok(rangeRepo.findAll());
    }

    @GetMapping("/ranges/{id}")
    public ResponseEntity<?> getRangeById(@PathVariable Long id, Authentication auth) {
        return rangeRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/ranges/{id}")
    public ResponseEntity<?> updateRange(@PathVariable Long id,
                                         @RequestBody Map<String, String> body,
                                         Authentication auth) {
        Optional<Range> rangeOpt = rangeRepo.findById(id);
        if (rangeOpt.isEmpty()) return ResponseEntity.notFound().build();
        Range range = rangeOpt.get();
        if (body.containsKey("testName")) range.setTestName(body.get("testName"));
        if (body.containsKey("description")) range.setDescription(body.get("description"));
        rangeRepo.save(range);
        return ResponseEntity.ok(Map.of("success", true, "message", "Range updated successfully"));
    }

    // ===== ADMIN PROFILE =====
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication auth) {
        Long adminId = getAdminId(auth);
        Optional<Admin> adminOpt = adminRepo.findById(adminId);
        if (adminOpt.isEmpty()) return ResponseEntity.notFound().build();
        Admin admin = adminOpt.get();
        admin.setPassword(null); // Don't send password
        return ResponseEntity.ok(admin);
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, String> body, Authentication auth) {
        Long adminId = getAdminId(auth);
        Optional<Admin> adminOpt = adminRepo.findById(adminId);
        if (adminOpt.isEmpty()) return ResponseEntity.notFound().build();
        Admin admin = adminOpt.get();
        if (body.containsKey("adminName")) admin.setAdminName(body.get("adminName"));
        if (body.containsKey("email")) admin.setEmail(body.get("email"));
        if (body.containsKey("mobileNumber")) admin.setMobileNumber(Long.parseLong(body.get("mobileNumber")));
        adminRepo.save(admin);
        return ResponseEntity.ok(Map.of("success", true, "message", "Profile updated"));
    }

    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> body, Authentication auth) {
        Long adminId = getAdminId(auth);
        Optional<Admin> adminOpt = adminRepo.findById(adminId);
        if (adminOpt.isEmpty()) return ResponseEntity.notFound().build();
        Admin admin = adminOpt.get();
        String currentPass = body.get("currentPassword");
        String newPass = body.get("newPassword");
        if (!passwordEncoder.matches(currentPass, admin.getPassword())) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Current password is incorrect"));
        }
        admin.setPassword(passwordEncoder.encode(newPass));
        adminRepo.save(admin);
        return ResponseEntity.ok(Map.of("success", true, "message", "Password changed successfully"));
    }
}
