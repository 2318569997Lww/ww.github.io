package com.oldfriends.Service;

import com.oldfriends.Dto.RegisterRequest;
import com.oldfriends.Entity.DailyLoginReward;
import com.oldfriends.Entity.SmsCode;
import com.oldfriends.Entity.User;
import com.oldfriends.Repository.DailyLoginRewardRepository;
import com.oldfriends.Repository.SmsCodeRepository;
import com.oldfriends.Repository.UserRepository;
import com.oldfriends.Util.AccountGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SmsCodeRepository smsCodeRepository;

    @Autowired
    private DailyLoginRewardRepository dailyLoginRewardRepository;

    @Autowired
    private CharmService charmService;

    /**
     * 发送注册验证码（只有注册时需要）
     */
    @Transactional
    public String sendRegisterCode(String phone) {
        // 检查手机号是否已注册
        if (userRepository.existsByPhone(phone)) {
            throw new RuntimeException("该手机号已注册");
        }

        String code = String.format("%06d", new Random().nextInt(999999));
        SmsCode smsCode = new SmsCode();
        smsCode.setPhone(phone);
        smsCode.setCode(code);
        smsCode.setExpireTime(LocalDateTime.now().plusMinutes(5));
        smsCode.setUsed(0);
        smsCodeRepository.save(smsCode);
        System.out.println("注册验证码: " + phone + " -> " + code);
        return code;
    }

    /**
     * 验证验证码
     */
    private boolean verifyCode(String phone, String code) {
        Optional<SmsCode> smsCodeOpt = smsCodeRepository.findTopByPhoneAndUsedOrderByIdDesc(phone, 0);
        if (smsCodeOpt.isEmpty()) {
            return false;
        }
        SmsCode smsCode = smsCodeOpt.get();
        if (smsCode.getExpireTime().isBefore(LocalDateTime.now())) {
            return false;
        }
        if (!smsCode.getCode().equals(code)) {
            return false;
        }
        smsCode.setUsed(1);
        smsCodeRepository.save(smsCode);
        return true;
    }

    /**
     * 注册新用户（需要手机号+验证码）
     * 系统自动分配唯一账号，默认密码123456
     */
    @Transactional
    public User register(RegisterRequest request) {
        // 验证验证码
        if (!verifyCode(request.getPhone(), request.getCode())) {
            throw new RuntimeException("验证码错误或已过期");
        }

        // 检查手机号是否已注册
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new RuntimeException("该手机号已注册");
        }

        // 检查邮箱是否已注册
        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("该邮箱已注册");
            }
        }

        // 生成唯一账号
        String account = generateUniqueAccount();

        // 创建新用户
        User user = new User();
        user.setPhone(request.getPhone());
        user.setAccount(account);
        user.setPassword("123456");  // 默认密码
        user.setEmail(request.getEmail());
        user.setNickname(request.getNickname() != null ? request.getNickname() : "用户" + account);
        user.setCharmValue(10);
        user.setDailyCharmQuota(10);
        user.setTodayUsedQuota(0);
        user.setStatus(1);

        return userRepository.save(user);
    }

    /**
     * 生成唯一账号（2个字母 + 5-13位数字）
     */
    private String generateUniqueAccount() {
        String account;
        do {
            StringBuilder sb = new StringBuilder();
            // 2个随机小写字母
            Random random = new Random();
            sb.append((char) ('a' + random.nextInt(26)));
            sb.append((char) ('a' + random.nextInt(26)));
            // 5-13位随机数字
            int digitLength = 5 + random.nextInt(9);
            for (int i = 0; i < digitLength; i++) {
                sb.append(random.nextInt(10));
            }
            account = sb.toString();
        } while (userRepository.existsByAccount(account));

        return account;
    }

    /**
     * 账号密码登录
     */
    public User loginByAccount(String account, String password) {
        User user = userRepository.findByAccountAndPassword(account, password)
                .orElseThrow(() -> new RuntimeException("账号或密码错误"));

        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被封禁");
        }

        user.setLastLoginTime(LocalDateTime.now());
        userRepository.save(user);

        return user;
    }

    /**
     * 手机号密码登录
     */
    public User loginByPhone(String phone, String password) {
        User user = userRepository.findByPhoneAndPassword(phone, password)
                .orElseThrow(() -> new RuntimeException("手机号或密码错误"));

        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被封禁");
        }

        user.setLastLoginTime(LocalDateTime.now());
        userRepository.save(user);

        return user;
    }

    /**
     * 邮箱密码登录
     */
    public User loginByEmail(String email, String password) {
        User user = userRepository.findByEmailAndPassword(email, password)
                .orElseThrow(() -> new RuntimeException("邮箱或密码错误"));

        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被封禁");
        }

        user.setLastLoginTime(LocalDateTime.now());
        userRepository.save(user);

        return user;
    }

    /**
     * 处理每日登录奖励
     */
    @Transactional
    public void processDailyLogin(Long userId) {
        LocalDate today = LocalDate.now();
        Optional<User> userOpt = userRepository.findById(userId);

        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // 刷新每日额度
            if (user.getLastQuotaDate() == null || !user.getLastQuotaDate().equals(today)) {
                user.setDailyCharmQuota(10);
                user.setTodayUsedQuota(0);
                user.setLastQuotaDate(today);
                userRepository.save(user);
            }

            // 检查今天是否已经领取过登录奖励
            Optional<DailyLoginReward> existingReward = dailyLoginRewardRepository.findByUserIdAndLoginDate(userId, today);

            if (existingReward.isEmpty()) {
                charmService.addCharmValue(userId, 10, "daily_login", "每日登录奖励");

                DailyLoginReward reward = new DailyLoginReward();
                reward.setUserId(userId);
                reward.setRewardAmount(10);
                reward.setLoginDate(today);
                dailyLoginRewardRepository.save(reward);
            }
        }
    }

    public User getUserInfo(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }
}
