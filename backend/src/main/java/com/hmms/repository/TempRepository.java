package com.hmms.repository;

import com.hmms.model.BodyTemperature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface TempRepository extends JpaRepository<BodyTemperature, Long> {
    long countByMemberIdIn(List<Long> memberIds);
    List<BodyTemperature> findByMemberIdOrderByEnterDateDesc(Long memberId);

    @Query("SELECT t FROM BodyTemperature t WHERE t.memberId = :mid AND t.enterDate BETWEEN :from AND :to ORDER BY t.enterDate DESC")
    List<BodyTemperature> findByMemberIdAndDateRange(@Param("mid") Long memberId, @Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("SELECT t FROM BodyTemperature t WHERE t.enterDate BETWEEN :from AND :to ORDER BY t.enterDate DESC")
    List<BodyTemperature> findByDateRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
