package com.zeroy.huamei.hospital.rpc.jiuzt.query;

import lombok.Data;

/**
 * 订单详情查询参数
 *
 * @author lty
 */
@Data
public class OrderDetailQuery {
    /**
     * 订单编号
     */
    private String orderNo;
    /**
     * 系统用户token
     */
    private String shortToken;
    /**
     * 用户唯一标识
     */
    private Long userId;

    public OrderDetailQuery(){}

    public static OrderDetailQuery mockOrderDetailQuery(){
        OrderDetailQuery query = new OrderDetailQuery();
        query.setOrderNo("220711748651399669");
        query.setUserId(2205660000111026L);
        return query;
    }
}
