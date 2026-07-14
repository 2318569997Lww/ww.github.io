package com.oldfriends.Dto;

import com.oldfriends.Entity.MomentComment;
import com.oldfriends.Entity.User;

public class CommentDTO {
    private Long id;
    private Long userId;
    private String userNickname;
    private String content;
    private String createdAt;

    public static CommentDTO fromComment(MomentComment comment, User user) {
        CommentDTO dto = new CommentDTO();
        dto.setId(comment.getId());
        dto.setUserId(comment.getUserId());
        dto.setUserNickname(user != null ? user.getNickname() : "");
        dto.setContent(comment.getContent());
        dto.setCreatedAt(comment.getCreatedAt().toString());
        return dto;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUserNickname() { return userNickname; }
    public void setUserNickname(String userNickname) { this.userNickname = userNickname; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
