package com.zeroy.huamei.hospital.api.dingdang.param;

import lombok.Data;

/**
 * 叮当回调 paramJson 内的订单业务参数
 */
@Data
public class DdkyOrderParam {
    /**
     * 三方订单id
     */
    private String thirdOrderId;

    /**
     * 订单状态
     * 2:已支付 3:配送中 4:妥投 6:取消 7:退款 8:药店配货中 9:已审核
     */
    private Integer orderStatus;

    /**
     * 配送员姓名（O2O配送中）
     */
    private String courierName;

    /**
     * 配送员手机号（O2O配送中）
     */
    private String courierMobile;

    /**
     * 配送员轨迹链接
     */
    private String deliverLocationUrl;

    /**
     * 物流单号（B2C配送中）
     */
    private String carriageNo;

    /**
     * 物流商名称（B2C配送中）
     */
    private String logisticsName;
}