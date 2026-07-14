package com.oldfriends.Entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 11)
    private String phone;

    @Column(unique = true, length = 50)
    private String account;

    @Column(length = 100)
    private String password = "123456";

    @Column(length = 100)
    private String email;

    @Column(length = 50)
    private String nickname = "";

    @Column(length = 500)
    private String avatarUrl = "";

    @Column(name = "charm_value")
    private Integer charmValue = 10;

    @Column(name = "daily_charm_quota")
    private Integer dailyCharmQuota = 10;

    @Column(name = "today_used_quota")
    private Integer todayUsedQuota = 0;

    @Column(name = "last_quota_date")
    private LocalDate lastQuotaDate;

    private Integer status = 1;

    @Column(name = "last_login_time")
    private LocalDateTime lastLoginTime;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public Integer getCharmValue() { return charmValue; }
    public void setCharmValue(Integer charmValue) { this.charmValue = charmValue; }

    public Integer getDailyCharmQuota() { return dailyCharmQuota; }
    public void setDailyCharmQuota(Integer dailyCharmQuota) { this.dailyCharmQuota = dailyCharmQuota; }

    public Integer getTodayUsedQuota() { return todayUsedQuota; }
    public void setTodayUsedQuota(Integer todayUsedQuota) { this.todayUsedQuota = todayUsedQuota; }

    public LocalDate getLastQuotaDate() { return lastQuotaDate; }
    public void setLastQuotaDate(LocalDate lastQuotaDate) { this.lastQuotaDate = lastQuotaDate; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public LocalDateTime getLastLoginTime() { return lastLoginTime; }
    public void setLastLoginTime(LocalDateTime lastLoginTime) { this.lastLoginTime = lastLoginTime; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
