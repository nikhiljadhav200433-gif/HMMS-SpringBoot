package com.hmms.repository;

import com.hmms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByMobileNumber(Long mobileNumber);
    boolean existsByEmail(String email);
    boolean existsByMobileNumber(Long mobileNumber);
}
