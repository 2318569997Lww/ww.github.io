package com.oldfriends.Repository;

import com.oldfriends.Entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT m FROM Message m WHERE (m.fromUserId = :userId1 AND m.toUserId = :userId2) OR (m.fromUserId = :userId2 AND m.toUserId = :userId1) ORDER BY m.createdAt ASC")
    List<Message> findConversation(@Param("userId1") Long userId1, @Param("userId2") Long userId2);

    // 获取用户未读消息数量
    @Query("SELECT COUNT(m) FROM Message m WHERE m.toUserId = :userId AND m.isRead = 0")
    long countUnreadMessages(@Param("userId") Long userId);

    // 获取与某个好友的未读消息数量
    @Query("SELECT COUNT(m) FROM Message m WHERE m.toUserId = :userId AND m.fromUserId = :fromUserId AND m.isRead = 0")
    long countUnreadFromFriend(@Param("userId") Long userId, @Param("fromUserId") Long fromUserId);

    // 获取所有未读消息的发送者列表（用于红点显示）
    @Query("SELECT DISTINCT m.fromUserId FROM Message m WHERE m.toUserId = :userId AND m.isRead = 0")
    List<Long> findUnreadSenders(@Param("userId") Long userId);

    // 标记与某个好友的消息为已读
    @Modifying
    @Transactional
    @Query("UPDATE Message m SET m.isRead = 1, m.readTime = CURRENT_TIMESTAMP WHERE m.toUserId = :userId AND m.fromUserId = :fromUserId AND m.isRead = 0")
    void markMessagesAsRead(@Param("userId") Long userId, @Param("fromUserId") Long fromUserId);
}
