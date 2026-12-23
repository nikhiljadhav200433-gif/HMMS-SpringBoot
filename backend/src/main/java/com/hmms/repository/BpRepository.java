package com.hmms.repository;

import com.hmms.model.BloodPressure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface BpRepository extends JpaRepository<BloodPressure, Long> {
    long countByMemberIdIn(List<Long> memberIds);
    List<BloodPressure> findByMemberIdOrderByEnterDateDesc(Long memberId);

    @Query("SELECT b FROM BloodPressure b WHERE b.memberId = :mid AND b.enterDate BETWEEN :from AND :to ORDER BY b.enterDate DESC")
    List<BloodPressure> findByMemberIdAndDateRange(@Param("mid") Long memberId, @Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("SELECT b FROM BloodPressure b WHERE b.enterDate BETWEEN :from AND :to ORDER BY b.enterDate DESC")
    List<BloodPressure> findByDateRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
