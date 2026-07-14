package com.oldfriends.Controller;

import com.oldfriends.Dto.MomentDTO;
import com.oldfriends.Dto.PublishMomentRequest;
import com.oldfriends.Dto.Result;
import com.oldfriends.Entity.Moment;
import com.oldfriends.Entity.MomentComment;
import com.oldfriends.Entity.MomentLikeRecord;
import com.oldfriends.Service.MomentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/moment")
@CrossOrigin(origins = "*")
public class MomentController {

    @Autowired
    private MomentService momentService;

    // 发布动态
    @PostMapping("/publish")
    public Result<Moment> publishMoment(@RequestBody PublishMomentRequest request) {
        try {
            Moment moment = momentService.publishMoment(
                    request.getUserId(),
                    request.getContent(),
                    request.getImages()
            );
            return Result.success(moment);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 获取好友朋友圈
    @GetMapping("/feed")
    public Result<List<MomentDTO>> getFriendMoments(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            List<MomentDTO> moments = momentService.getFriendMoments(userId, page, size);
            return Result.success(moments);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 获取动态的点赞用户列表
    @GetMapping("/likes")
    public Result<List<MomentLikeRecord>> getMomentLikes(@RequestParam Long momentId) {
        try {
            List<MomentLikeRecord> likes = momentService.getMomentLikes(momentId);
            return Result.success(likes);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 点赞
    @PostMapping("/like")
    public Result<String> likeMoment(@RequestParam Long momentId, @RequestParam Long userId) {
        try {
            momentService.likeMoment(momentId, userId);
            return Result.success("点赞成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 取消点赞
    @PostMapping("/unlike")
    public Result<String> unlikeMoment(@RequestParam Long momentId, @RequestParam Long userId) {
        try {
            momentService.unlikeMoment(momentId, userId);
            return Result.success("取消点赞");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 评论
    @PostMapping("/comment")
    public Result<MomentComment> commentMoment(
            @RequestParam Long momentId,
            @RequestParam Long userId,
            @RequestParam String content) {
        try {
            MomentComment comment = momentService.commentMoment(momentId, userId, content);
            return Result.success(comment);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 删除动态
    @DeleteMapping("/delete")
    public Result<String> deleteMoment(@RequestParam Long momentId, @RequestParam Long userId) {
        try {
            momentService.deleteMoment(momentId, userId);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    // 获取指定用户的动态
    @GetMapping("/user-moments")
    public Result<List<MomentDTO>> getUserMoments(@RequestParam Long userId) {
        try {
            List<MomentDTO> moments = momentService.getUserMoments(userId);
            return Result.success(moments);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
