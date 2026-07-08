package com.zeroy.huamei.hospital.jiuzt.order.query;

import lombok.Data;

import javax.validation.constraints.NotEmpty;

/**
 * @author lty
 */
@Data
public class OrderStatusQuery {
    @NotEmpty(message = "token不可为空")
    private String shortToken;
    @NotEmpty(message = "订单编号不可为空")
    private String orderNo;
}
