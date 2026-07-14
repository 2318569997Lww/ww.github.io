package com.oldfriends.Entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "charm_gift_record")
public class CharmGiftRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "from_user_id", nullable = false)
    private Long fromUserId;

    @Column(name = "from_user_nickname", length = 50)
    private String fromUserNickname;

    @Column(name = "to_user_id", nullable = false)
    private Long toUserId;

    @Column(name = "to_user_nickname", length = 50)
    private String toUserNickname;

    private Integer amount;

    @Column(name = "gift_name", length = 50)
    private String giftName = "礼物";

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFromUserId() { return fromUserId; }
    public void setFromUserId(Long fromUserId) { this.fromUserId = fromUserId; }

    public String getFromUserNickname() { return fromUserNickname; }
    public void setFromUserNickname(String fromUserNickname) { this.fromUserNickname = fromUserNickname; }

    public Long getToUserId() { return toUserId; }
    public void setToUserId(Long toUserId) { this.toUserId = toUserId; }

    public String getToUserNickname() { return toUserNickname; }
    public void setToUserNickname(String toUserNickname) { this.toUserNickname = toUserNickname; }

    public Integer getAmount() { return amount; }
    public void setAmount(Integer amount) { this.amount = amount; }

    public String getGiftName() { return giftName; }
    public void setGiftName(String giftName) { this.giftName = giftName; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
