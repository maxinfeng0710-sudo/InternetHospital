package com.zeroy.huamei.hospital.api.jiuzt.dto;

import lombok.Data;

import java.util.List;

/**
 * @author lty
 * 订单发货信息同步对象
 */
@Data
public class DeliverySyncParam extends BaseParam {
    /**
     * 九州通订单号
     */
    private String orderCode;
    /**
     * 快递包裹数组信息
     */
    private List<OrderPackageBean> orderPackageList;
}
