package com.rs.mapper;

import com.rs.model.mall.BalanceDetail;
import com.rs.model.mall.UserBalance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 余额相关数据访问。
 */
@Mapper
public interface BalanceMapper {

    UserBalance getBalance(Long userId);

    void insertBalance(UserBalance balance);

    /**
     * 增加余额（充值/管理员增加），同步累加 total_recharge。
     *
     * @return 影响行数
     */
    int addBalance(@Param("userId") Long userId, @Param("amount") Long amount);

    /**
     * 扣减余额（消费/管理员减少），同步累加 total_spend。
     * 乐观锁：余额不足时影响行数为 0。
     *
     * @return 影响行数
     */
    int deductBalance(@Param("userId") Long userId, @Param("amount") Long amount);

    void addDetail(BalanceDetail detail);

    List<BalanceDetail> queryDetailList(@Param("userId") Long userId, @Param("type") Integer type);
}
