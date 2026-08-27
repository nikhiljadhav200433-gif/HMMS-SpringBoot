package com.hmms.controller;

import com.hmms.model.BloodSugar;
import com.hmms.model.Member;
import com.hmms.repository.MemberRepository;
import com.hmms.repository.SugarRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/user/sugar")
@CrossOrigin(origins = "*")
public class SugarController {

    @Autowired private SugarRepository sugarRepo;
    @Autowired private MemberRepository memberRepo;

    private Long getUserId(Authentication auth) {
        return Long.parseLong(auth.getName());
    }

    @PostMapping
    public ResponseEntity<?> addSugar(@RequestBody Map<String, Object> body, Authentication auth) {
        Long userId = getUserId(auth);
        Long memberId = Long.parseLong(body.get("memberId").toString());
        Optional<Member> memberOpt = memberRepo.findById(memberId);
        if (memberOpt.isEmpty() || !memberOpt.get().getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Unauthorized"));
        }
        BloodSugar sugar = new BloodSugar();
        sugar.setMemberId(memberId);
        sugar.setTypeoftest(body.get("typeoftest").toString());
        sugar.setBloodSugar(Integer.parseInt(body.get("bloodSugar").toString()));
        sugarRepo.save(sugar);
        return ResponseEntity.ok(Map.of("success", true, "message", "Sugar Monitoring detail has been added."));
    }

    @GetMapping("/members")
    public ResponseEntity<?> getMembers(Authentication auth) {
        return ResponseEntity.ok(memberRepo.findByUserId(getUserId(auth)));
    }

    @GetMapping("/history/{memberId}")
    public ResponseEntity<?> getSugarHistory(@PathVariable Long memberId, Authentication auth) {
        Long userId = getUserId(auth);
        Optional<Member> memberOpt = memberRepo.findById(memberId);
        if (memberOpt.isEmpty() || !memberOpt.get().getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of("message", "Unauthorized"));
        }
        List<BloodSugar> records = sugarRepo.findByMemberIdOrderByEnterDateDesc(memberId);
        return ResponseEntity.ok(Map.of("member", memberOpt.get(), "records", records));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSugar(@PathVariable Long id, Authentication auth) {
        Long userId = getUserId(auth);
        Optional<BloodSugar> opt = sugarRepo.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Member member = memberRepo.findById(opt.get().getMemberId()).orElse(null);
        if (member == null || !member.getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of("message", "Unauthorized"));
        }
        sugarRepo.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Record deleted"));
    }

    @GetMapping("/report")
    public ResponseEntity<?> getSugarReport(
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
        List<BloodSugar> records = sugarRepo.findByMemberIdAndDateRange(memberId, from, to);
        return ResponseEntity.ok(Map.of("member", memberOpt.get(), "records", records));
    }
}
