package com.hmms.repository;

import com.hmms.model.BloodSugar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface SugarRepository extends JpaRepository<BloodSugar, Long> {
    long countByMemberIdIn(List<Long> memberIds);
    List<BloodSugar> findByMemberIdOrderByEnterDateDesc(Long memberId);

    @Query("SELECT s FROM BloodSugar s WHERE s.memberId = :mid AND s.enterDate BETWEEN :from AND :to ORDER BY s.enterDate DESC")
    List<BloodSugar> findByMemberIdAndDateRange(@Param("mid") Long memberId, @Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("SELECT s FROM BloodSugar s WHERE s.enterDate BETWEEN :from AND :to ORDER BY s.enterDate DESC")
    List<BloodSugar> findByDateRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
