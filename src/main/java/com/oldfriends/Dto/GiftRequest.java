package com.oldfriends.Dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GiftRequest {

    @NotNull(message = "发送方ID不能为空")
    private Long fromUserId;

    @NotNull(message = "接收方ID不能为空")
    private Long toUserId;

    @NotNull(message = "魅力值数量不能为空")
    @Min(value = 1, message = "魅力值至少为1")
    private Integer charmAmount;

    private String giftName = "礼物";
}
