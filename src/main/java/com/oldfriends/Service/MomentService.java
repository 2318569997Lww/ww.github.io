package com.oldfriends.Service;

import com.oldfriends.Dto.CommentDTO;
import com.oldfriends.Dto.MomentDTO;
import com.oldfriends.Entity.*;
import com.oldfriends.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MomentService {

    @Autowired
    private MomentRepository momentRepository;

    @Autowired
    private MomentLikeRepository momentLikeRepository;

    @Autowired
    private MomentLikeRecordRepository momentLikeRecordRepository;

    @Autowired
    private MomentCommentRepository momentCommentRepository;

    @Autowired
    private UserRepository userRepository;

    // 发布动态
    @Transactional
    public Moment publishMoment(Long userId, String content, String images) {
        Moment moment = new Moment();
        moment.setUserId(userId);
        moment.setContent(content == null ? "" : content);
        moment.setImages(images == null ? "" : images);
        moment.setLikeCount(0);
        moment.setCommentCount(0);
        moment.setStatus(1);
        return momentRepository.save(moment);
    }

    // 获取好友朋友圈
    public List<MomentDTO> getFriendMoments(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        List<Moment> moments = momentRepository.findFriendMoments(userId, pageable);

        List<MomentDTO> result = new ArrayList<>();
        for (Moment moment : moments) {
            Optional<User> user = userRepository.findById(moment.getUserId());
            boolean isLiked = momentLikeRecordRepository.existsByMomentIdAndUserId(moment.getId(), userId);

            List<MomentComment> comments = momentCommentRepository.findByMomentIdOrderByCreatedAtAsc(moment.getId());
            List<CommentDTO> commentDTOs = comments.stream()
                    .map(c -> {
                        Optional<User> commentUser = userRepository.findById(c.getUserId());
                        return CommentDTO.fromComment(c, commentUser.orElse(null));
                    })
                    .collect(Collectors.toList());

            MomentDTO dto = MomentDTO.fromMoment(moment, user.orElse(null), isLiked, commentDTOs);
            result.add(dto);
        }
        return result;
    }

    // 获取动态的点赞用户列表
    public List<MomentLikeRecord> getMomentLikes(Long momentId) {
        return momentLikeRecordRepository.findByMomentIdOrderByCreatedAtDesc(momentId);
    }

    // 点赞
    @Transactional
    public void likeMoment(Long momentId, Long userId) {
        if (momentLikeRecordRepository.existsByMomentIdAndUserId(momentId, userId)) {
            throw new RuntimeException("已经点赞过了");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Moment moment = momentRepository.findById(momentId)
                .orElseThrow(() -> new RuntimeException("动态不存在"));

        MomentLikeRecord record = new MomentLikeRecord();
        record.setMomentId(momentId);
        record.setUserId(userId);
        record.setUserNickname(user.getNickname());
        momentLikeRecordRepository.save(record);

        moment.setLikeCount(moment.getLikeCount() + 1);
        momentRepository.save(moment);
    }

    // 取消点赞
    @Transactional
    public void unlikeMoment(Long momentId, Long userId) {
        momentLikeRecordRepository.deleteByMomentIdAndUserId(momentId, userId);

        Moment moment = momentRepository.findById(momentId)
                .orElseThrow(() -> new RuntimeException("动态不存在"));
        moment.setLikeCount(Math.max(0, moment.getLikeCount() - 1));
        momentRepository.save(moment);
    }

    // 评论
    @Transactional
    public MomentComment commentMoment(Long momentId, Long userId, String content) {
        Moment moment = momentRepository.findById(momentId)
                .orElseThrow(() -> new RuntimeException("动态不存在"));

        MomentComment comment = new MomentComment();
        comment.setMomentId(momentId);
        comment.setUserId(userId);
        comment.setContent(content);
        MomentComment saved = momentCommentRepository.save(comment);

        moment.setCommentCount(moment.getCommentCount() + 1);
        momentRepository.save(moment);

        return saved;
    }

    // 删除动态
    @Transactional
    public void deleteMoment(Long momentId, Long userId) {
        Moment moment = momentRepository.findById(momentId)
                .orElseThrow(() -> new RuntimeException("动态不存在"));

        if (!moment.getUserId().equals(userId)) {
            throw new RuntimeException("只能删除自己的动态");
        }

        moment.setStatus(0);
        momentRepository.save(moment);
    }
    /**
     * 获取指定用户的动态（用于查看他人主页）
     */
    public List<MomentDTO> getUserMoments(Long userId) {
        List<Moment> moments = momentRepository.findByUserIdOrderByCreatedAtDesc(userId);
        List<MomentDTO> result = new ArrayList<>();
        for (Moment moment : moments) {
            Optional<User> user = userRepository.findById(moment.getUserId());
            // 检查当前用户是否点赞（这里传入null表示不检查）
            List<MomentComment> comments = momentCommentRepository.findByMomentIdOrderByCreatedAtAsc(moment.getId());
            List<CommentDTO> commentDTOs = comments.stream()
                    .map(c -> {
                        Optional<User> commentUser = userRepository.findById(c.getUserId());
                        return CommentDTO.fromComment(c, commentUser.orElse(null));
                    })
                    .collect(Collectors.toList());

            MomentDTO dto = MomentDTO.fromMoment(moment, user.orElse(null), false, commentDTOs);
            result.add(dto);
        }
        return result;
    }
}
