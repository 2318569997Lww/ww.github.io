package com.oldfriends.Repository;

import com.oldfriends.Entity.MomentLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface MomentLikeRepository extends JpaRepository<MomentLike, Long> {

    Optional<MomentLike> findByMomentIdAndUserId(Long momentId, Long userId);

    long countByMomentId(Long momentId);
}
