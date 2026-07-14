package com.oldfriends.Controller;

import com.oldfriends.Dto.*;
import com.oldfriends.Entity.User;
import com.oldfriends.Service.AuthService;
import com.oldfriends.Service.CharmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private CharmService charmService;

    /**
     * 发送注册验证码（只有注册需要）
     */
    @PostMapping("/send-register-code")
    public Result<String> sendRegisterCode(@RequestParam String phone) {
        try {
            String code = authService.sendRegisterCode(phone);
            return Result.success("验证码已发送");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 注册新用户（需要验证码）
     */
    @PostMapping("/register")
    public Result<LoginResponse> register(@RequestBody RegisterRequest request) {
        try {
            User user = authService.register(request);

            LoginResponse response = new LoginResponse();
            response.setUserId(user.getId());
            response.setAccount(user.getAccount());
            response.setPhone(user.getPhone());
            response.setEmail(user.getEmail());
            response.setNickname(user.getNickname());
            response.setAvatarUrl(user.getAvatarUrl());
            response.setCharmValue(user.getCharmValue());
            response.setDailyCharmQuota(user.getDailyCharmQuota());
            response.setTodayUsedQuota(user.getTodayUsedQuota());
            response.setToken("token_" + user.getId());

            return Result.success(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 账号密码登录
     */
    @PostMapping("/login-by-account")
    public Result<LoginResponse> loginByAccount(@RequestBody LoginByAccountRequest request) {
        try {
            User user = authService.loginByAccount(request.getAccount(), request.getPassword());

            // 处理每日登录奖励
            authService.processDailyLogin(user.getId());

            // 重新获取最新信息
            user = authService.getUserInfo(user.getId());

            LoginResponse response = new LoginResponse();
            response.setUserId(user.getId());
            response.setAccount(user.getAccount());
            response.setPhone(user.getPhone());
            response.setEmail(user.getEmail());
            response.setNickname(user.getNickname());
            response.setAvatarUrl(user.getAvatarUrl());
            response.setCharmValue(user.getCharmValue());
            response.setDailyCharmQuota(user.getDailyCharmQuota());
            response.setTodayUsedQuota(user.getTodayUsedQuota());
            response.setToken("token_" + user.getId());

            return Result.success(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 手机号密码登录
     */
    @PostMapping("/login-by-phone")
    public Result<LoginResponse> loginByPhone(@RequestBody LoginByPhoneRequest request) {
        try {
            User user = authService.loginByPhone(request.getPhone(), request.getPassword());

            authService.processDailyLogin(user.getId());
            user = authService.getUserInfo(user.getId());

            LoginResponse response = new LoginResponse();
            response.setUserId(user.getId());
            response.setAccount(user.getAccount());
            response.setPhone(user.getPhone());
            response.setEmail(user.getEmail());
            response.setNickname(user.getNickname());
            response.setAvatarUrl(user.getAvatarUrl());
            response.setCharmValue(user.getCharmValue());
            response.setDailyCharmQuota(user.getDailyCharmQuota());
            response.setTodayUsedQuota(user.getTodayUsedQuota());
            response.setToken("token_" + user.getId());

            return Result.success(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 邮箱密码登录
     */
    @PostMapping("/login-by-email")
    public Result<LoginResponse> loginByEmail(@RequestBody LoginByEmailRequest request) {
        try {
            User user = authService.loginByEmail(request.getEmail(), request.getPassword());

            authService.processDailyLogin(user.getId());
            user = authService.getUserInfo(user.getId());

            LoginResponse response = new LoginResponse();
            response.setUserId(user.getId());
            response.setAccount(user.getAccount());
            response.setPhone(user.getPhone());
            response.setEmail(user.getEmail());
            response.setNickname(user.getNickname());
            response.setAvatarUrl(user.getAvatarUrl());
            response.setCharmValue(user.getCharmValue());
            response.setDailyCharmQuota(user.getDailyCharmQuota());
            response.setTodayUsedQuota(user.getTodayUsedQuota());
            response.setToken("token_" + user.getId());

            return Result.success(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/user-info")
    public Result<User> getUserInfo(@RequestParam Long userId) {
        try {
            User user = authService.getUserInfo(userId);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
