package com.rs.model.dto.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理员调整用户余额请求。
 * amount 正数表示增加，负数表示减少（单位：分）。
 */
@Data
public class BalanceAdjustReqDTO {

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "变动金额不能为空")
    private Long amount;

    private String comment;
}
