package com.oldfriends.Service;

import com.oldfriends.Entity.CharmGiftRecord;
import com.oldfriends.Entity.CharmTransaction;
import com.oldfriends.Entity.User;
import com.oldfriends.Repository.CharmGiftRecordRepository;
import com.oldfriends.Repository.CharmTransactionRepository;
import com.oldfriends.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class CharmService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CharmTransactionRepository charmTransactionRepository;

    @Autowired
    private CharmGiftRecordRepository charmGiftRecordRepository;

    /**
     * 增加魅力值
     */
    @Transactional
    public void addCharmValue(Long userId, Integer amount, String type, String remark) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        int oldValue = user.getCharmValue();
        int newValue = oldValue + amount;

        // 记录流水
        CharmTransaction transaction = new CharmTransaction();
        transaction.setUserId(userId);
        transaction.setAmount(amount);
        transaction.setType(type);
        transaction.setBalanceBefore(oldValue);
        transaction.setBalanceAfter(newValue);
        transaction.setRemark(remark);
        charmTransactionRepository.save(transaction);

        // 更新余额
        user.setCharmValue(newValue);
        userRepository.save(user);
    }

    /**
     * 扣除魅力值
     */
    @Transactional
    public void deductCharmValue(Long userId, Integer amount, String type, String remark) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        int oldValue = user.getCharmValue();
        if (oldValue < amount) {
            throw new RuntimeException("魅力值不足，当前拥有: " + oldValue + ", 需要: " + amount);
        }

        int newValue = oldValue - amount;

        // 记录流水
        CharmTransaction transaction = new CharmTransaction();
        transaction.setUserId(userId);
        transaction.setAmount(-amount);
        transaction.setType(type);
        transaction.setBalanceBefore(oldValue);
        transaction.setBalanceAfter(newValue);
        transaction.setRemark(remark);
        charmTransactionRepository.save(transaction);

        // 更新余额
        user.setCharmValue(newValue);
        userRepository.save(user);
    }

    /**
     * 赠送礼物（带每日额度限制）
     */
    @Transactional
    public void sendGiftWithQuota(Long fromUserId, Long toUserId, Integer amount, String giftName) {
        // 不能给自己送礼
        if (fromUserId.equals(toUserId)) {
            throw new RuntimeException("不能给自己送礼");
        }

        // 检查对方是否存在
        User toUser = userRepository.findById(toUserId)
                .orElseThrow(() -> new RuntimeException("接收方用户不存在"));

        // 获取赠送者信息
        User fromUser = userRepository.findById(fromUserId)
                .orElseThrow(() -> new RuntimeException("赠送者不存在"));

        // 检查今日剩余额度
        LocalDate today = LocalDate.now();
        if (fromUser.getLastQuotaDate() == null || !fromUser.getLastQuotaDate().equals(today)) {
            // 刷新额度
            fromUser.setDailyCharmQuota(10);
            fromUser.setTodayUsedQuota(0);
            fromUser.setLastQuotaDate(today);
            userRepository.save(fromUser);
        }

        int remainingQuota = fromUser.getDailyCharmQuota() - fromUser.getTodayUsedQuota();
        if (remainingQuota < amount) {
            throw new RuntimeException("今日剩余赠送额度不足，还剩 " + remainingQuota + " 魅力值");
        }

        // 扣自己的魅力值（从总余额扣）
        deductCharmValue(fromUserId, amount, "gift_out",
                "送给 " + toUser.getNickname() + ": " + giftName);

        // 加对方的魅力值
        addCharmValue(toUserId, amount, "gift_in",
                "收到 " + fromUser.getNickname() + " 的礼物: " + giftName);

        // 更新今日已使用额度
        fromUser.setTodayUsedQuota(fromUser.getTodayUsedQuota() + amount);
        userRepository.save(fromUser);

        // 记录送礼记录
        CharmGiftRecord record = new CharmGiftRecord();
        record.setFromUserId(fromUserId);
        record.setFromUserNickname(fromUser.getNickname());
        record.setToUserId(toUserId);
        record.setToUserNickname(toUser.getNickname());
        record.setAmount(amount);
        record.setGiftName(giftName);
        charmGiftRecordRepository.save(record);
    }

    /**
     * 获取用户收到的礼物记录
     */
    public List<CharmGiftRecord> getReceivedGifts(Long userId) {
        return charmGiftRecordRepository.findByToUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * 获取用户送出的礼物记录
     */
    public List<CharmGiftRecord> getSentGifts(Long userId) {
        return charmGiftRecordRepository.findByFromUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * 获取用户魅力值余额
     */
    public Integer getCharmBalance(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return user.getCharmValue();
    }

    /**
     * 获取用户魅力值流水
     */
    public List<CharmTransaction> getTransactionsByUserId(Long userId) {
        return charmTransactionRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * 获取今日剩余赠送额度
     */
    public int getRemainingQuota(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        LocalDate today = LocalDate.now();
        if (user.getLastQuotaDate() == null || !user.getLastQuotaDate().equals(today)) {
            return user.getDailyCharmQuota();
        }

        return user.getDailyCharmQuota() - user.getTodayUsedQuota();
    }
}
