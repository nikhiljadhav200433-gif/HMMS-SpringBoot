package com.hmms.controller;

import com.hmms.model.Member;
import com.hmms.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/user/members")
@CrossOrigin(origins = "*")
public class MemberController {

    @Autowired private MemberRepository memberRepo;

    private Long getUserId(Authentication auth) {
        return Long.parseLong(auth.getName());
    }

    // GET all members of logged-in user
    @GetMapping
    public ResponseEntity<?> getMembers(Authentication auth) {
        Long userId = getUserId(auth);
        List<Member> members = memberRepo.findByUserId(userId);
        return ResponseEntity.ok(members);
    }

    // GET single member
    @GetMapping("/{id}")
    public ResponseEntity<?> getMember(@PathVariable Long id, Authentication auth) {
        Long userId = getUserId(auth);
        Optional<Member> memberOpt = memberRepo.findById(id);
        if (memberOpt.isEmpty() || !memberOpt.get().getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of("message", "Member not found"));
        }
        return ResponseEntity.ok(memberOpt.get());
    }

    // POST - add new member
    @PostMapping
    public ResponseEntity<?> addMember(@RequestBody Member member, Authentication auth) {
        Long userId = getUserId(auth);
        member.setUserId(userId);
        member.setId(null);
        Member saved = memberRepo.save(member);
        return ResponseEntity.ok(Map.of("success", true, "message", "Member added successfully", "id", saved.getId()));
    }

    // PUT - update member
    @PutMapping("/{id}")
    public ResponseEntity<?> updateMember(@PathVariable Long id, @RequestBody Member updated, Authentication auth) {
        Long userId = getUserId(auth);
        Optional<Member> memberOpt = memberRepo.findById(id);
        if (memberOpt.isEmpty() || !memberOpt.get().getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of("message", "Member not found"));
        }
        Member member = memberOpt.get();
        member.setFullName(updated.getFullName());
        member.setGender(updated.getGender());
        member.setAge(updated.getAge());
        member.setWeight(updated.getWeight());
        member.setRelation(updated.getRelation());
        memberRepo.save(member);
        return ResponseEntity.ok(Map.of("success", true, "message", "Member updated successfully"));
    }

    // DELETE member
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMember(@PathVariable Long id, Authentication auth) {
        Long userId = getUserId(auth);
        Optional<Member> memberOpt = memberRepo.findById(id);
        if (memberOpt.isEmpty() || !memberOpt.get().getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of("message", "Member not found"));
        }
        memberRepo.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Member deleted successfully"));
    }
}
