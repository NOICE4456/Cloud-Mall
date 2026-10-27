package com.rs.service;

import com.rs.model.PageResult;
import com.rs.model.dto.req.BalanceAdjustReqDTO;
import com.rs.model.dto.res.BalanceHistoryResDTO;
import com.rs.model.dto.res.BalanceInfoResDTO;
import com.rs.model.mall.UserBalance;

/**
 * 用户余额服务。
 */
public interface BalanceService {

    /** 查询当前登录用户余额信息 */
    BalanceInfoResDTO info();

    /** 分页查询当前登录用户余额明细 */
    PageResult<BalanceHistoryResDTO> history(Integer page, Integer size, Integer type);

    /** 管理员调整指定用户余额（amount 正加负减，单位分） */
    void adjust(BalanceAdjustReqDTO reqDTO);

    /**
     * 获取或初始化用户余额账户。
     */
    UserBalance getOrInitBalance(Long userId);

    /**
     * 消费扣款并记录明细（事务内调用）。
     *
     * @param amount 消费金额（分，正数）
     * @return 扣款后余额
     */
    Long consume(Long userId, Long amount, String comment, String orderNo);
}
