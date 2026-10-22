package com.rs.service.impl;

import com.alipay.easysdk.factory.Factory;
import com.rs.client.RabbitClient;
import com.rs.enums.RespCode;
import com.rs.exception.CommonException;
import com.rs.mapper.OrderMapper;
import com.rs.model.order.Order;
import com.rs.service.PayService;
import com.rs.util.PayUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PayServiceImpl implements PayService {

    /**
     * 模拟支付成功标记。
     * 前端收到该字符串时跳过「渲染支付宝表单并提交」，直接跳转支付成功页。
     */
    public static final String MOCK_PAY_SUCCESS = "MOCK_PAY_SUCCESS";

    private final PayUtil payUtil;

    private final OrderMapper orderMapper;

    private final RabbitClient rabbitClient;

    /**
     * 是否启用真实支付宝支付。
     * 默认 false —— 走本地模拟支付，无需任何支付宝凭证。
     * 需要接真实沙箱时置为 true，并补齐 rs.alipay 下的 app-id / 密钥。
     */
    @Value("${rs.alipay.enable:false}")
    private boolean alipayEnabled;

    /**
     * 支付订单
     *
     * @param orderId 订单id
     * @return 模拟支付返回 {@link #MOCK_PAY_SUCCESS}；真实支付返回支付宝表单 HTML
     */
    @Override
    public String payOrder(String orderId) {
        Order order = orderMapper.queryByOrderId(orderId);
        if (order == null) {
            throw new CommonException(RespCode.ORDER_NOT_EXIST, "订单不存在");
        }
        if (order.getStatus() != null && order.getStatus() != 0) {
            throw new CommonException(RespCode.ORDER_NOT_EXIST, "订单当前状态不可支付");
        }

        // ---- 模拟支付：不依赖支付宝，直接把订单置为已支付 ----
        if (!alipayEnabled) {
            orderMapper.updateAliPayStatus(orderId);
            // 与支付宝回调保持一致，触发积分等后续流程
            rabbitClient.sendMsg("rs.ticket.order", "order.point", orderId);
            log.info("【模拟支付】订单 {} 已支付成功（未调用支付宝）", orderId);
            return MOCK_PAY_SUCCESS;
        }

        // ---- 真实支付宝 ----
        try {
            return payUtil.createAliPay(orderId, order.getAmount(), "支付订单" + orderId);
        } catch (Exception e) {
            log.error("创建支付宝订单失败", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public String payNotify(HttpServletRequest request) throws Exception {
        log.info("支付宝支付回调");
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        for (String name : requestParams.keySet()) {
            params.put(name, request.getParameter(name));
        }
        String orderId = params.get("out_trade_no");
        if (Factory.Payment.Common().verifyNotify(params)) {
            orderMapper.updateAliPayStatus(orderId);
        }
        rabbitClient.sendMsg("rs.ticket.order", "order.point", orderId);
        return "success";
    }
}
