package com.oldfriends.Repository;

import com.oldfriends.Entity.DailyLoginReward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface DailyLoginRewardRepository extends JpaRepository<DailyLoginReward, Long> {
    Optional<DailyLoginReward> findByUserIdAndLoginDate(Long userId, LocalDate loginDate);
}
