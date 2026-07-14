package com.oldfriends.Controller;

import com.oldfriends.Dto.Result;
import com.oldfriends.Entity.Friendship;
import com.oldfriends.Entity.User;
import com.oldfriends.Repository.FriendshipRepository;
import com.oldfriends.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/friendship")
@CrossOrigin(origins = "*")
public class FriendshipController {

    @Autowired
    private FriendshipRepository friendshipRepository;

    @Autowired
    private UserRepository userRepository;

    // 获取好友列表（已确认的）
    @GetMapping("/list")
    public Result<List<User>> getFriendList(@RequestParam Long userId) {
        try {
            List<Friendship> friendships = friendshipRepository.findByUserIdAndStatus(userId, 1);
            List<User> friends = new ArrayList<>();
            for (Friendship f : friendships) {
                Optional<User> friend = userRepository.findById(f.getFriendId());
                friend.ifPresent(friends::add);
            }
            return Result.success(friends);
        } catch (Exception e) {
            return Result.error("获取好友列表失败: " + e.getMessage());
        }
    }

    // 获取待确认的好友申请（别人发给我的）
    @GetMapping("/pending")
    public Result<List<User>> getPendingRequests(@RequestParam Long userId) {
        try {
            List<Friendship> friendships = friendshipRepository.findByFriendIdAndStatus(userId, 0);
            List<User> users = new ArrayList<>();
            for (Friendship f : friendships) {
                Optional<User> user = userRepository.findById(f.getUserId());
                user.ifPresent(users::add);
            }
            return Result.success(users);
        } catch (Exception e) {
            return Result.error("获取申请列表失败: " + e.getMessage());
        }
    }

    // 添加好友
    @PostMapping("/add")
    public Result<String> addFriend(@RequestParam Long userId, @RequestParam Long friendId) {
        try {
            // 不能添加自己
            if (userId.equals(friendId)) {
                return Result.error("不能添加自己为好友");
            }

            // 检查是否已经是好友
            Optional<Friendship> existing = friendshipRepository.findByUserIdAndFriendId(userId, friendId);
            if (existing.isPresent()) {
                Friendship f = existing.get();
                if (f.getStatus() == 1) {
                    return Result.error("已经是好友了");
                } else if (f.getStatus() == 0) {
                    return Result.error("已发送过好友申请");
                }
            }

            // 创建好友申请
            Friendship friendship = new Friendship();
            friendship.setUserId(userId);
            friendship.setFriendId(friendId);
            friendship.setStatus(0);
            friendshipRepository.save(friendship);

            return Result.success("好友申请已发送");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("添加好友失败: " + e.getMessage());
        }
    }

    // 同意好友申请
    @PostMapping("/accept")
    public Result<String> acceptFriend(@RequestParam Long userId, @RequestParam Long friendId) {
        try {
            // 找到好友申请（friendId 发送给 userId 的申请）
            Optional<Friendship> friendship = friendshipRepository.findByUserIdAndFriendId(friendId, userId);
            if (friendship.isPresent()) {
                Friendship f = friendship.get();
                if (f.getStatus() == 1) {
                    return Result.error("已经是好友了");
                }
                f.setStatus(1);
                friendshipRepository.save(f);

                // 双向添加好友关系
                Optional<Friendship> reverse = friendshipRepository.findByUserIdAndFriendId(userId, friendId);
                if (reverse.isPresent()) {
                    reverse.get().setStatus(1);
                    friendshipRepository.save(reverse.get());
                } else {
                    Friendship newReverse = new Friendship();
                    newReverse.setUserId(userId);
                    newReverse.setFriendId(friendId);
                    newReverse.setStatus(1);
                    friendshipRepository.save(newReverse);
                }

                return Result.success("已添加为好友");
            }
            return Result.error("好友申请不存在");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("操作失败: " + e.getMessage());
        }
    }

    // 拒绝好友申请
    @PostMapping("/reject")
    public Result<String> rejectFriend(@RequestParam Long userId, @RequestParam Long friendId) {
        try {
            Optional<Friendship> friendship = friendshipRepository.findByUserIdAndFriendId(friendId, userId);
            if (friendship.isPresent()) {
                friendshipRepository.delete(friendship.get());
                return Result.success("已拒绝好友申请");
            }
            return Result.error("好友申请不存在");
        } catch (Exception e) {
            return Result.error("操作失败: " + e.getMessage());
        }
    }
}
