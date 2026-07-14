package com.oldfriends.Repository;

import com.oldfriends.Entity.UnreadCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public interface UnreadCountRepository extends JpaRepository<UnreadCount, Long> {

    Optional<UnreadCount> findByUserIdAndFromUserId(Long userId, Long fromUserId);

    List<UnreadCount> findByUserIdOrderByLastMsgTimeDesc(Long userId);

    @Modifying
    @Transactional
    @Query("UPDATE UnreadCount u SET u.unreadCount = 0 WHERE u.userId = :userId AND u.fromUserId = :fromUserId")
    void clearUnreadCount(@Param("userId") Long userId, @Param("fromUserId") Long fromUserId);

    @Modifying
    @Transactional
    @Query("DELETE FROM UnreadCount u WHERE u.userId = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
