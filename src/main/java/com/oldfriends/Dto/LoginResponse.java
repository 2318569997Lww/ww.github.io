package com.oldfriends.Dto;

public class LoginResponse {
    private String token;
    private Long userId;
    private String account;
    private String phone;
    private String email;
    private String nickname;
    private String avatarUrl;
    private Integer charmValue;
    private Integer dailyCharmQuota;
    private Integer todayUsedQuota;

    public LoginResponse() {
    }

    // Getters and Setters
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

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
}
