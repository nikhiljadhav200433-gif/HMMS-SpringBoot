package com.hmms.controller;

import com.hmms.model.Member;
import com.hmms.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Counts for the logged-in user's own members, plus the normal test ranges. */
@RestController
@RequestMapping("/api/user/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    @Autowired private MemberRepository memberRepo;
    @Autowired private BpRepository bpRepo;
    @Autowired private SugarRepository sugarRepo;
    @Autowired private TempRepository tempRepo;
    @Autowired private RangeRepository rangeRepo;

    @GetMapping
    public ResponseEntity<?> getDashboard(Authentication auth) {
        List<Long> memberIds = memberRepo.findByUserId(Long.parseLong(auth.getName()))
                .stream().map(Member::getId).toList();
        return ResponseEntity.ok(Map.of(
                "totalMembers", memberIds.size(),
                "totalBp", bpRepo.countByMemberIdIn(memberIds),
                "totalSugar", sugarRepo.countByMemberIdIn(memberIds),
                "totalTemp", tempRepo.countByMemberIdIn(memberIds),
                "ranges", rangeRepo.findAll()));
    }
}
