package com.oldfriends.Controller;

import com.oldfriends.Dto.Result;
import com.oldfriends.Entity.Message;
import com.oldfriends.Entity.UnreadCount;
import com.oldfriends.Service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/message")
@CrossOrigin(origins = "*")
public class MessageController {

    @Autowired
    private MessageService messageService;

    // 发送消息
    @PostMapping("/send")
    public Result<Message> sendMessage(@RequestBody Message message) {
        try {
            Message saved = messageService.sendMessage(message);
            return Result.success(saved);
        } catch (Exception e) {
            return Result.error("发送消息失败: " + e.getMessage());
        }
    }

    // 获取两个人的聊天记录
    @GetMapping("/list")
    public Result<List<Message>> getMessages(@RequestParam Long userId1, @RequestParam Long userId2) {
        try {
            List<Message> messages = messageService.getConversation(userId1, userId2);
            return Result.success(messages);
        } catch (Exception e) {
            return Result.error("获取消息失败: " + e.getMessage());
        }
    }

    // 标记消息为已读（进入聊天页面时调用）
    @PostMapping("/mark-read")
    public Result<String> markMessagesAsRead(@RequestParam Long userId, @RequestParam Long fromUserId) {
        try {
            messageService.markMessagesAsRead(userId, fromUserId);
            return Result.success("已标记为已读");
        } catch (Exception e) {
            return Result.error("操作失败: " + e.getMessage());
        }
    }

    // 获取总未读消息数量（用于全局红点）
    @GetMapping("/total-unread")
    public Result<Map<String, Object>> getTotalUnreadCount(@RequestParam Long userId) {
        try {
            long count = messageService.getTotalUnreadCount(userId);
            Map<String, Object> result = new HashMap<>();
            result.put("totalUnread", count);
            result.put("hasUnread", count > 0);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取失败: " + e.getMessage());
        }
    }

    // 获取所有未读消息统计（用于好友列表红点）
    @GetMapping("/unread-stats")
    public Result<List<UnreadCount>> getUnreadStats(@RequestParam Long userId) {
        try {
            List<UnreadCount> stats = messageService.getUnreadStats(userId);
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error("获取失败: " + e.getMessage());
        }
    }

    // 获取与某个好友的未读消息数量
    @GetMapping("/unread-with-friend")
    public Result<Map<String, Object>> getUnreadWithFriend(@RequestParam Long userId, @RequestParam Long friendId) {
        try {
            long count = messageService.getUnreadCountWithFriend(userId, friendId);
            Map<String, Object> result = new HashMap<>();
            result.put("friendId", friendId);
            result.put("unreadCount", count);
            result.put("hasUnread", count > 0);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取失败: " + e.getMessage());
        }
    }
}
