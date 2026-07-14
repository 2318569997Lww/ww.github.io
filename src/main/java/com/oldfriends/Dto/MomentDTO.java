package com.oldfriends.Dto;

import com.oldfriends.Entity.Moment;
import com.oldfriends.Entity.User;
import java.time.LocalDateTime;
import java.util.List;

public class MomentDTO {
    private Long id;
    private Long userId;
    private String userNickname;
    private String userAvatar;
    private String content;
    private String[] images;
    private Integer likeCount;
    private Integer commentCount;
    private Boolean isLiked;  // 当前用户是否点赞
    private List<CommentDTO> comments;
    private LocalDateTime createdAt;

    public static MomentDTO fromMoment(Moment moment, User user, Boolean isLiked, List<CommentDTO> comments) {
        MomentDTO dto = new MomentDTO();
        dto.setId(moment.getId());
        dto.setUserId(moment.getUserId());
        dto.setUserNickname(user != null ? user.getNickname() : "");
        dto.setUserAvatar(user != null ? user.getAvatarUrl() : "");
        dto.setContent(moment.getContent());
        dto.setImages(moment.getImages().split(","));
        dto.setLikeCount(moment.getLikeCount());
        dto.setCommentCount(moment.getCommentCount());
        dto.setIsLiked(isLiked != null && isLiked);
        dto.setComments(comments);
        dto.setCreatedAt(moment.getCreatedAt());
        return dto;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUserNickname() { return userNickname; }
    public void setUserNickname(String userNickname) { this.userNickname = userNickname; }

    public String getUserAvatar() { return userAvatar; }
    public void setUserAvatar(String userAvatar) { this.userAvatar = userAvatar; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String[] getImages() { return images; }
    public void setImages(String[] images) { this.images = images; }

    public Integer getLikeCount() { return likeCount; }
    public void setLikeCount(Integer likeCount) { this.likeCount = likeCount; }

    public Integer getCommentCount() { return commentCount; }
    public void setCommentCount(Integer commentCount) { this.commentCount = commentCount; }

    public Boolean getIsLiked() { return isLiked; }
    public void setIsLiked(Boolean isLiked) { this.isLiked = isLiked; }

    public List<CommentDTO> getComments() { return comments; }
    public void setComments(List<CommentDTO> comments) { this.comments = comments; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
