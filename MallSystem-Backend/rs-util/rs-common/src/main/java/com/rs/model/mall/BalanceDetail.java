package com.rs.model.mall;

import com.rs.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

/**
 * 余额明细表 (balance_detail) 实体类。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BalanceDetail extends BaseModel implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 类型：1-充值，2-消费，3-退款，4-管理员调整 */
    public static final int TYPE_RECHARGE = 1;
    public static final int TYPE_CONSUME = 2;
    public static final int TYPE_REFUND = 3;
    public static final int TYPE_ADMIN = 4;

    private Long id;

    private Long userId;

    private Integer type;

    /** 变动金额（分），正数增加、负数减少 */
    private Long amount;

    /** 变动后余额（分） */
    private Long balanceAfter;

    private String comment;

    private String orderNo;
}
