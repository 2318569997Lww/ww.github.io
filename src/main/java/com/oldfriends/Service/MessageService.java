package com.oldfriends.Service;

import com.oldfriends.Entity.Message;
import com.oldfriends.Entity.UnreadCount;
import com.oldfriends.Repository.MessageRepository;
import com.oldfriends.Repository.UnreadCountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UnreadCountRepository unreadCountRepository;

    // 发送消息
    @Transactional
    public Message sendMessage(Message message) {
        message.setIsRead(0);
        message.setCreatedAt(LocalDateTime.now());
        Message saved = messageRepository.save(message);

        // 更新未读消息计数
        updateUnreadCount(message.getToUserId(), message.getFromUserId());

        return saved;
    }

    // 更新未读消息计数
    private void updateUnreadCount(Long toUserId, Long fromUserId) {
        Optional<UnreadCount> existing = unreadCountRepository.findByUserIdAndFromUserId(toUserId, fromUserId);

        if (existing.isPresent()) {
            UnreadCount uc = existing.get();
            uc.setUnreadCount(uc.getUnreadCount() + 1);
            uc.setLastMsgTime(LocalDateTime.now());
            unreadCountRepository.save(uc);
        } else {
            UnreadCount uc = new UnreadCount();
            uc.setUserId(toUserId);
            uc.setFromUserId(fromUserId);
            uc.setUnreadCount(1);
            uc.setLastMsgTime(LocalDateTime.now());
            unreadCountRepository.save(uc);
        }
    }

    // 获取两个人的聊天记录
    public List<Message> getConversation(Long userId1, Long userId2) {
        return messageRepository.findConversation(userId1, userId2);
    }

    // 标记消息为已读
    @Transactional
    public void markMessagesAsRead(Long userId, Long fromUserId) {
        messageRepository.markMessagesAsRead(userId, fromUserId);
        unreadCountRepository.clearUnreadCount(userId, fromUserId);
    }

    // 获取用户所有未读消息的发送者列表
    public List<Long> getUnreadSenders(Long userId) {
        return messageRepository.findUnreadSenders(userId);
    }

    // 获取总未读消息数量
    public long getTotalUnreadCount(Long userId) {
        return messageRepository.countUnreadMessages(userId);
    }

    // 获取与某个好友的未读消息数量
    public long getUnreadCountWithFriend(Long userId, Long friendId) {
        return messageRepository.countUnreadFromFriend(userId, friendId);
    }

    // 获取所有未读消息统计（用于前端显示红点）
    public List<UnreadCount> getUnreadStats(Long userId) {
        return unreadCountRepository.findByUserIdOrderByLastMsgTimeDesc(userId);
    }
}
