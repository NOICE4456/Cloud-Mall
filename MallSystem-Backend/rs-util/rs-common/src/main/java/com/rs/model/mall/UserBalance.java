package com.rs.model.mall;

import com.rs.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户余额账户表 (user_balance) 实体类。
 * 余额以「分」为单位存储，避免浮点误差。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UserBalance extends BaseModel implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long userId;

    /** 当前余额（分） */
    private Long balance;

    /** 累计充值（分） */
    private Long totalRecharge;

    /** 累计消费（分） */
    private Long totalSpend;
}
