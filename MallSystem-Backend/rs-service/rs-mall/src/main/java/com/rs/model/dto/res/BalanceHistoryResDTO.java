package com.rs.model.dto.res;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 余额明细。
 */
@Data
public class BalanceHistoryResDTO {

    private Long id;

    /** 类型：1-充值，2-消费，3-退款，4-管理员调整 */
    private Integer type;

    private String typeText;

    /** 变动金额（分），正数增加、负数减少 */
    private Long amount;

    /** 变动后余额（分） */
    private Long balanceAfter;

    private String comment;

    private String orderNo;

    private LocalDateTime createTime;
}
