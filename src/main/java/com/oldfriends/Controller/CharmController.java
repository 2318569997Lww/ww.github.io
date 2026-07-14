package com.oldfriends.Controller;

import com.oldfriends.Dto.GiftRequest;
import com.oldfriends.Dto.Result;
import com.oldfriends.Entity.CharmGiftRecord;
import com.oldfriends.Entity.CharmTransaction;
import com.oldfriends.Service.CharmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/charm")
@CrossOrigin(origins = "*")
public class CharmController {

    @Autowired
    private CharmService charmService;

    // 获取我的魅力值
    @GetMapping("/balance")
    public Result<Integer> getBalance(@RequestParam Long userId) {
        try {
            Integer balance = charmService.getCharmBalance(userId);
            return Result.success(balance);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 赠送魅力值（带每日额度限制）
    @PostMapping("/gift")
    public Result<String> sendGift(@RequestBody GiftRequest request) {
        try {
            charmService.sendGiftWithQuota(
                    request.getFromUserId(),
                    request.getToUserId(),
                    request.getCharmAmount(),
                    request.getGiftName()
            );
            return Result.success("赠送成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 获取魅力值流水
    @GetMapping("/my-transactions")
    public Result<List<CharmTransaction>> getMyTransactions(@RequestParam Long userId) {
        try {
            List<CharmTransaction> transactions = charmService.getTransactionsByUserId(userId);
            return Result.success(transactions);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 获取用户收到的礼物记录
    @GetMapping("/received-gifts")
    public Result<List<CharmGiftRecord>> getReceivedGifts(@RequestParam Long userId) {
        try {
            List<CharmGiftRecord> gifts = charmService.getReceivedGifts(userId);
            return Result.success(gifts);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 获取用户送出的礼物记录
    @GetMapping("/sent-gifts")
    public Result<List<CharmGiftRecord>> getSentGifts(@RequestParam Long userId) {
        try {
            List<CharmGiftRecord> gifts = charmService.getSentGifts(userId);
            return Result.success(gifts);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 获取今日剩余赠送额度
    @GetMapping("/remaining-quota")
    public Result<Map<String, Object>> getRemainingQuota(@RequestParam Long userId) {
        try {
            int remaining = charmService.getRemainingQuota(userId);
            Map<String, Object> quota = new HashMap<>();
            quota.put("remainingQuota", remaining);
            quota.put("message", remaining > 0 ? "今日还可赠送 " + remaining + " 魅力值" : "今日额度已用完");
            return Result.success(quota);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
