package com.rs.model.dto.res;

import lombok.Data;

/**
 * 用户余额信息。
 */
@Data
public class BalanceInfoResDTO {

    /** 当前余额（分） */
    private Long balance;

    /** 累计充值（分） */
    private Long totalRecharge;

    /** 累计消费（分） */
    private Long totalSpend;
}
