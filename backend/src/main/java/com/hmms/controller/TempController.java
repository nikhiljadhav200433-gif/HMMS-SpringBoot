package com.hmms.controller;

import com.hmms.model.BodyTemperature;
import com.hmms.model.Member;
import com.hmms.repository.MemberRepository;
import com.hmms.repository.TempRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/user/temperature")
@CrossOrigin(origins = "*")
public class TempController {

    @Autowired private TempRepository tempRepo;
    @Autowired private MemberRepository memberRepo;

    private Long getUserId(Authentication auth) {
        return Long.parseLong(auth.getName());
    }

    @PostMapping
    public ResponseEntity<?> addTemp(@RequestBody Map<String, Object> body, Authentication auth) {
        Long userId = getUserId(auth);
        Long memberId = Long.parseLong(body.get("memberId").toString());
        Optional<Member> memberOpt = memberRepo.findById(memberId);
        if (memberOpt.isEmpty() || !memberOpt.get().getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Unauthorized"));
        }
        BodyTemperature temp = new BodyTemperature();
        temp.setMemberId(memberId);
        temp.setBodyTemperature(Integer.parseInt(body.get("bodyTemperature").toString()));
        tempRepo.save(temp);
        return ResponseEntity.ok(Map.of("success", true, "message", "Temperature detail has been added."));
    }

    @GetMapping("/members")
    public ResponseEntity<?> getMembers(Authentication auth) {
        return ResponseEntity.ok(memberRepo.findByUserId(getUserId(auth)));
    }

    @GetMapping("/history/{memberId}")
    public ResponseEntity<?> getTempHistory(@PathVariable Long memberId, Authentication auth) {
        Long userId = getUserId(auth);
        Optional<Member> memberOpt = memberRepo.findById(memberId);
        if (memberOpt.isEmpty() || !memberOpt.get().getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of("message", "Unauthorized"));
        }
        List<BodyTemperature> records = tempRepo.findByMemberIdOrderByEnterDateDesc(memberId);
        return ResponseEntity.ok(Map.of("member", memberOpt.get(), "records", records));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTemp(@PathVariable Long id, Authentication auth) {
        Long userId = getUserId(auth);
        Optional<BodyTemperature> opt = tempRepo.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Member member = memberRepo.findById(opt.get().getMemberId()).orElse(null);
        if (member == null || !member.getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of("message", "Unauthorized"));
        }
        tempRepo.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Record deleted"));
    }

    @GetMapping("/report")
    public ResponseEntity<?> getTempReport(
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
        List<BodyTemperature> records = tempRepo.findByMemberIdAndDateRange(memberId, from, to);
        return ResponseEntity.ok(Map.of("member", memberOpt.get(), "records", records));
    }
}
