package com.hmms.controller;

import com.hmms.model.BloodPressure;
import com.hmms.model.Member;
import com.hmms.repository.BpRepository;
import com.hmms.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/user/bp")
@CrossOrigin(origins = "*")
public class BpController {

    @Autowired private BpRepository bpRepo;
    @Autowired private MemberRepository memberRepo;

    private Long getUserId(Authentication auth) {
        return Long.parseLong(auth.getName());
    }

    // POST - Add BP reading
    @PostMapping
    public ResponseEntity<?> addBp(@RequestBody Map<String, Object> body, Authentication auth) {
        Long userId = getUserId(auth);
        Long memberId = Long.parseLong(body.get("memberId").toString());

        // Verify member belongs to user
        Optional<Member> memberOpt = memberRepo.findById(memberId);
        if (memberOpt.isEmpty() || !memberOpt.get().getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Unauthorized"));
        }

        BloodPressure bp = new BloodPressure();
        bp.setMemberId(memberId);
        bp.setSys(Integer.parseInt(body.get("sys").toString()));
        bp.setDia(Integer.parseInt(body.get("dia").toString()));
        bp.setPulses(Integer.parseInt(body.get("pulses").toString()));
        bpRepo.save(bp);

        return ResponseEntity.ok(Map.of("success", true, "message", "Blood Pressure detail has been added."));
    }

    // GET - History for a member (list of members with member info)
    @GetMapping("/members")
    public ResponseEntity<?> getMembersWithBp(Authentication auth) {
        Long userId = getUserId(auth);
        List<Member> members = memberRepo.findByUserId(userId);
        return ResponseEntity.ok(members);
    }

    // GET - BP readings for a specific member
    @GetMapping("/history/{memberId}")
    public ResponseEntity<?> getBpHistory(@PathVariable Long memberId, Authentication auth) {
        Long userId = getUserId(auth);
        Optional<Member> memberOpt = memberRepo.findById(memberId);
        if (memberOpt.isEmpty() || !memberOpt.get().getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of("message", "Unauthorized"));
        }
        List<BloodPressure> records = bpRepo.findByMemberIdOrderByEnterDateDesc(memberId);
        Map<String, Object> result = new HashMap<>();
        result.put("member", memberOpt.get());
        result.put("records", records);
        return ResponseEntity.ok(result);
    }

    // DELETE - Delete a BP record
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBp(@PathVariable Long id, Authentication auth) {
        Long userId = getUserId(auth);
        Optional<BloodPressure> bpOpt = bpRepo.findById(id);
        if (bpOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        // Verify ownership via member
        Member member = memberRepo.findById(bpOpt.get().getMemberId()).orElse(null);
        if (member == null || !member.getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of("message", "Unauthorized"));
        }
        bpRepo.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Record deleted"));
    }

    // GET - Date range report
    @GetMapping("/report")
    public ResponseEntity<?> getBpReport(
            @RequestParam Long memberId,
            @RequestParam String fromDate,
            @RequestParam String toDate,
            Authentication auth) {
        Long userId = getUserId(auth);
        Optional<Member> memberOpt = memberRepo.findById(memberId);
        if (memberOpt.isEmpty() || !memberOpt.get().getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of("message", "Unauthorized"));
        }
        LocalDateTime from = LocalDate.parse(fromDate).atStartOfDay();
        LocalDateTime to = LocalDate.parse(toDate).atTime(23, 59, 59);
        List<BloodPressure> records = bpRepo.findByMemberIdAndDateRange(memberId, from, to);
        Map<String, Object> result = new HashMap<>();
        result.put("member", memberOpt.get());
        result.put("records", records);
        return ResponseEntity.ok(result);
    }
}
