package com.oldfriends.Dto;

public class PublishMomentRequest {
    private Long userId;
    private String content;
    private String images;  // 逗号分隔的图片URL

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getImages() { return images; }
    public void setImages(String images) { this.images = images; }
}
