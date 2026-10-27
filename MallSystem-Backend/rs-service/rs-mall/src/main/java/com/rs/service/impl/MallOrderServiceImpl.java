package com.rs.service.impl;

import com.github.pagehelper.Page;
import com.rs.enums.RespCode;
import com.rs.exception.CommonException;
import com.rs.mapper.ItemMapper;
import com.rs.mapper.MallOrderMapper;
import com.rs.model.PageResult;
import com.rs.model.dto.req.ExchangeReqDTO;
import com.rs.model.dto.res.ExchangeResDTO;
import com.rs.model.dto.res.MallOrderResDTO;
import com.rs.model.mall.Item;
import com.rs.model.mall.MallOrder;
import com.rs.service.BalanceService;
import com.rs.service.MallOrderService;
import com.rs.util.PageUtil;
import com.rs.util.RedisIdUtil;
import com.rs.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 商城订单服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallOrderServiceImpl implements MallOrderService {

    private final MallOrderMapper mallOrderMapper;
    private final ItemMapper itemMapper;
    private final BalanceService balanceService;

    private final RedisIdUtil redisIdUtil;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExchangeResDTO exchange(ExchangeReqDTO exchangeReqDTO) {
        // 1. 获取当前用户ID
        Long userId = UserContext.get();
        if (userId == null) {
            throw new CommonException(RespCode.UNAUTHORIZED, "用户未登录");
        }

        // 2. 查询商品信息
        Item item = itemMapper.getItemById(exchangeReqDTO.getItemId());
        if (item == null) {
            throw new CommonException(RespCode.DATA_NOT_EXIST, "商品不存在");
        }
        if (item.getStatus() == null || item.getStatus() != 1) {
            throw new CommonException(RespCode.DATA_NOT_EXIST, "商品已下架");
        }
        // 抢购商品未到开始时间不允许购买
        if (item.getIsPanic() != null && item.getIsPanic() == 1
                && item.getPanicStartTime() != null
                && LocalDateTime.now().isBefore(item.getPanicStartTime())) {
            throw new CommonException(RespCode.DATA_NOT_CONSISTENT, "抢购尚未开始");
        }
        if (item.getStock() < exchangeReqDTO.getQuantity()) {
            throw new CommonException(RespCode.DATA_NOT_EXIST, "商品库存不足");
        }

        // 3. 计算总金额（分）
        Long totalAmount = (long) item.getPrice() * exchangeReqDTO.getQuantity();

        // 4. 预生成订单号
        String orderNumber = redisIdUtil.nextId("icr:mall:order" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy:MM:dd")));

        // 5. 扣减库存（乐观锁）
        int stockResult = itemMapper.deductStock(exchangeReqDTO.getItemId(), exchangeReqDTO.getQuantity());
        if (stockResult == 0) {
            throw new CommonException(RespCode.DATA_NOT_CONSISTENT, "库存扣减失败，商品可能已售罄");
        }

        // 6. 增加销量
        itemMapper.increaseSold(exchangeReqDTO.getItemId(), exchangeReqDTO.getQuantity());

        // 7. 余额支付（模拟支付：先判断余额是否足够，再扣减）
        Long remainingBalance = balanceService.consume(userId, totalAmount, "购买商品：" + item.getName(), orderNumber);

        // 8. 创建订单
        MallOrder order = new MallOrder();
        order.setOrderNumber(orderNumber);
        order.setUserId(userId);
        order.setItemId(item.getId());
        order.setItemName(item.getName());
        order.setItemImage(item.getImage());
        order.setQuantity(exchangeReqDTO.getQuantity());
        order.setUnitPrice(item.getPrice());
        order.setTotalPoints(totalAmount.intValue());
        order.setPayType(1); // 1-余额（模拟支付）
        order.setRecipientName(exchangeReqDTO.getRecipientName());
        order.setRecipientPhone(exchangeReqDTO.getRecipientPhone());
        order.setRecipientAddress(exchangeReqDTO.getRecipientAddress());
        order.setStatus(0); // 0-待发货
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        order.setCreateBy(userId);
        order.setUpdateBy(userId);

        mallOrderMapper.createOrder(order);

        log.info("用户 {} 成功购买商品 {}, 订单号: {}, 消费金额: {} 分, 剩余余额: {} 分",
                userId, item.getName(), order.getOrderNumber(), totalAmount, remainingBalance);

        return new ExchangeResDTO(true, order.getOrderNumber(), remainingBalance);
    }

    @Override
    public PageResult<MallOrderResDTO> getUserOrders(Integer page, Integer size, Integer status) {
        // 获取当前用户ID
        Long userId = UserContext.get();
        if (userId == null) {
            throw new CommonException(RespCode.UNAUTHORIZED, "用户未登录");
        }

        // 分页查询
        PageUtil.startPage(page, size);
        List<MallOrder> orders = mallOrderMapper.queryUserOrders(userId, status);

        // 转换为DTO
        List<MallOrderResDTO> records = orders.stream().map(order -> {
            MallOrderResDTO dto = new MallOrderResDTO();
            dto.setOrderNumber(order.getOrderNumber());
            dto.setItemId(order.getItemId());
            dto.setItemName(order.getItemName());
            dto.setItemImage(order.getItemImage());
            dto.setQuantity(order.getQuantity());
            dto.setUnitPrice(order.getUnitPrice());
            dto.setTotalPoints(order.getTotalPoints());
            dto.setRecipientName(order.getRecipientName());
            dto.setRecipientPhone(order.getRecipientPhone());
            dto.setRecipientAddress(order.getRecipientAddress());
            dto.setStatus(order.getStatus());
            dto.setStatusText(getStatusText(order.getStatus()));
            dto.setShipTime(order.getShipTime());
            dto.setCompleteTime(order.getCompleteTime());
            dto.setCreateTime(order.getCreateTime());
            return dto;
        }).collect(Collectors.toList());

        return PageUtil.buildPageResultFromSource((Page<?>) orders, records);
    }

    @Override
    public PageResult<MallOrderResDTO> adminPage(String orderNumber, Long userId, Integer status, Integer pageNum, Integer pageSize) {
        PageUtil.startPage(pageNum, pageSize);
        List<MallOrder> orders = mallOrderMapper.adminPage(orderNumber, userId, status);
        List<MallOrderResDTO> records = orders.stream().map(order -> {
            MallOrderResDTO dto = new MallOrderResDTO();
            dto.setOrderNumber(order.getOrderNumber());
            dto.setItemId(order.getItemId());
            dto.setItemName(order.getItemName());
            dto.setItemImage(order.getItemImage());
            dto.setQuantity(order.getQuantity());
            dto.setUnitPrice(order.getUnitPrice());
            dto.setTotalPoints(order.getTotalPoints());
            dto.setRecipientName(order.getRecipientName());
            dto.setRecipientPhone(order.getRecipientPhone());
            dto.setRecipientAddress(order.getRecipientAddress());
            dto.setStatus(order.getStatus());
            dto.setStatusText(getStatusText(order.getStatus()));
            dto.setShipTime(order.getShipTime());
            dto.setCompleteTime(order.getCompleteTime());
            dto.setCreateTime(order.getCreateTime());
            return dto;
        }).collect(Collectors.toList());
        return PageUtil.buildPageResultFromSource((Page<?>) orders, records);
    }

    @Override
    public void adminShip(String orderNumber) {
        MallOrder order = mallOrderMapper.findByOrderNumber(orderNumber);
        if (order == null) {
            throw new CommonException(RespCode.DATA_NOT_EXIST, "订单不存在");
        }
        Integer currentStatus = order.getStatus();
        if (currentStatus == null) {
            throw new CommonException(RespCode.DATA_NOT_CONSISTENT, "订单状态异常");
        }
        if (currentStatus != 0) {
            throw new CommonException(RespCode.DATA_NOT_CONSISTENT, "当前状态不允许发货");
        }

        int updated = mallOrderMapper.updateShip(orderNumber, 0, 1);
        if (updated <= 0) {
            throw new CommonException(RespCode.DATA_NOT_CONSISTENT, "发货失败，订单状态已变更");
        }
    }

    /**
     * 获取订单状态文本
     */
    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待发货";
            case 1: return "已发货";
            case 2: return "已完成";
            case 3: return "已取消";
            default: return "未知";
        }
    }
}
