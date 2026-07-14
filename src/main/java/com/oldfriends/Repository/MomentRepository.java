package com.oldfriends.Repository;

import com.oldfriends.Entity.Moment;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MomentRepository extends JpaRepository<Moment, Long> {

    // 获取好友的动态（包括自己的）
    @Query("SELECT m FROM Moment m WHERE m.userId IN " +
            "(SELECT f.friendId FROM Friendship f WHERE f.userId = :userId AND f.status = 1) " +
            "OR m.userId = :userId ORDER BY m.createdAt DESC")
    List<Moment> findFriendMoments(@Param("userId") Long userId, Pageable pageable);

    // 获取用户的动态
    List<Moment> findByUserIdOrderByCreatedAtDesc(Long userId);

}
