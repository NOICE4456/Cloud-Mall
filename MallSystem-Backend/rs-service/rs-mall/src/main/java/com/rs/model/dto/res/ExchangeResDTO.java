package com.rs.model.dto.res;

import lombok.Data;

/**
 * 商品购买响应DTO
 */
@Data
public class ExchangeResDTO {

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 订单号
     */
    private String orderNumber;

    /**
     * 剩余余额（分）
     */
    private Long remainingBalance;

    public ExchangeResDTO(Boolean success, String orderNumber, Long remainingBalance) {
        this.success = success;
        this.orderNumber = orderNumber;
        this.remainingBalance = remainingBalance;
    }
}
