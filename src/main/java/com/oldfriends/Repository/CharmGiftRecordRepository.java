package com.oldfriends.Repository;

import com.oldfriends.Entity.CharmGiftRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CharmGiftRecordRepository extends JpaRepository<CharmGiftRecord, Long> {
    List<CharmGiftRecord> findByToUserIdOrderByCreatedAtDesc(Long toUserId);
    List<CharmGiftRecord> findByFromUserIdOrderByCreatedAtDesc(Long fromUserId);
}
