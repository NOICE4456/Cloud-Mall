package com.rs.service.impl;

import com.github.pagehelper.Page;
import com.rs.enums.RespCode;
import com.rs.exception.CommonException;
import com.rs.mapper.BalanceMapper;
import com.rs.model.PageResult;
import com.rs.model.dto.req.BalanceAdjustReqDTO;
import com.rs.model.dto.res.BalanceHistoryResDTO;
import com.rs.model.dto.res.BalanceInfoResDTO;
import com.rs.model.mall.BalanceDetail;
import com.rs.model.mall.UserBalance;
import com.rs.service.BalanceService;
import com.rs.util.PageUtil;
import com.rs.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户余额服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BalanceServiceImpl implements BalanceService {

    private final BalanceMapper balanceMapper;

    @Override
    public BalanceInfoResDTO info() {
        Long userId = UserContext.get();
        if (userId == null) {
            throw new CommonException(RespCode.UNAUTHORIZED, "用户未登录");
        }
        UserBalance b = getOrInitBalance(userId);
        BalanceInfoResDTO dto = new BalanceInfoResDTO();
        dto.setBalance(b.getBalance());
        dto.setTotalRecharge(b.getTotalRecharge());
        dto.setTotalSpend(b.getTotalSpend());
        return dto;
    }

    @Override
    public PageResult<BalanceHistoryResDTO> history(Integer page, Integer size, Integer type) {
        Long userId = UserContext.get();
        if (userId == null) {
            throw new CommonException(RespCode.UNAUTHORIZED, "用户未登录");
        }
        PageUtil.startPage(page, size);
        List<BalanceDetail> list = balanceMapper.queryDetailList(userId, type);
        List<BalanceHistoryResDTO> records = list.stream().map(this::toHistoryDTO).collect(Collectors.toList());
        return PageUtil.buildPageResultFromSource((Page<?>) list, records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjust(BalanceAdjustReqDTO reqDTO) {
        Long operatorId = UserContext.get();
        Long userId = reqDTO.getUserId();
        Long amount = reqDTO.getAmount();
        if (amount == null || amount == 0) {
            throw new CommonException(RespCode.DATA_NOT_CONSISTENT, "变动金额不能为0");
        }
        if (userId == null) {
            throw new CommonException(RespCode.DATA_NOT_CONSISTENT, "用户ID不能为空");
        }
        getOrInitBalance(userId);

        int result;
        if (amount > 0) {
            result = balanceMapper.addBalance(userId, amount);
        } else {
            result = balanceMapper.deductBalance(userId, -amount);
        }
        if (result == 0) {
            throw new CommonException(RespCode.DATA_NOT_CONSISTENT, "余额不足，调整失败");
        }

        UserBalance after = balanceMapper.getBalance(userId);
        BalanceDetail detail = new BalanceDetail();
        detail.setUserId(userId);
        detail.setType(BalanceDetail.TYPE_ADMIN);
        detail.setAmount(amount);
        detail.setBalanceAfter(after.getBalance());
        detail.setComment(reqDTO.getComment() != null && !reqDTO.getComment().isEmpty()
                ? reqDTO.getComment() : "管理员调整");
        detail.setCreateBy(operatorId);
        detail.setUpdateBy(operatorId);
        balanceMapper.addDetail(detail);

        log.info("管理员 {} 调整用户 {} 余额：{} 分", operatorId, userId, amount);
    }

    @Override
    public UserBalance getOrInitBalance(Long userId) {
        UserBalance balance = balanceMapper.getBalance(userId);
        if (balance == null) {
            balance = new UserBalance();
            balance.setUserId(userId);
            balance.setBalance(0L);
            balance.setTotalRecharge(0L);
            balance.setTotalSpend(0L);
            balance.setCreateBy(userId);
            balance.setUpdateBy(userId);
            balanceMapper.insertBalance(balance);
            balance = balanceMapper.getBalance(userId);
        }
        return balance;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long consume(Long userId, Long amount, String comment, String orderNo) {
        getOrInitBalance(userId);
        int result = balanceMapper.deductBalance(userId, amount);
        if (result == 0) {
            throw new CommonException(RespCode.DATA_NOT_CONSISTENT, "余额不足");
        }
        UserBalance after = balanceMapper.getBalance(userId);
        BalanceDetail detail = new BalanceDetail();
        detail.setUserId(userId);
        detail.setType(BalanceDetail.TYPE_CONSUME);
        detail.setAmount(-amount);
        detail.setBalanceAfter(after.getBalance());
        detail.setComment(comment);
        detail.setOrderNo(orderNo);
        detail.setCreateBy(userId);
        detail.setUpdateBy(userId);
        balanceMapper.addDetail(detail);
        return after.getBalance();
    }

    private BalanceHistoryResDTO toHistoryDTO(BalanceDetail d) {
        BalanceHistoryResDTO r = new BalanceHistoryResDTO();
        r.setId(d.getId());
        r.setType(d.getType());
        r.setTypeText(typeText(d.getType()));
        r.setAmount(d.getAmount());
        r.setBalanceAfter(d.getBalanceAfter());
        r.setComment(d.getComment());
        r.setOrderNo(d.getOrderNo());
        r.setCreateTime(d.getCreateTime());
        return r;
    }

    private String typeText(Integer type) {
        if (type == null) {
            return "";
        }
        switch (type) {
            case BalanceDetail.TYPE_RECHARGE: return "充值";
            case BalanceDetail.TYPE_CONSUME: return "消费";
            case BalanceDetail.TYPE_REFUND: return "退款";
            case BalanceDetail.TYPE_ADMIN: return "管理员调整";
            default: return "未知";
        }
    }
}
