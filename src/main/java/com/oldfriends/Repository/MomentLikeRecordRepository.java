package com.oldfriends.Repository;

import com.oldfriends.Entity.MomentLikeRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MomentLikeRecordRepository extends JpaRepository<MomentLikeRecord, Long> {
    List<MomentLikeRecord> findByMomentIdOrderByCreatedAtDesc(Long momentId);
    boolean existsByMomentIdAndUserId(Long momentId, Long userId);
    void deleteByMomentIdAndUserId(Long momentId, Long userId);
}
