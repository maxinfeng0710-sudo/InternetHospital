package com.zeroy.huamei.hospital.rpc.dingdang.dto.req;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 订单推送接口-业务请求参数
 * 对应接口 paramJson 字段内容
 * 接口cmd: ddky.thirdopen.order.push
 * 金额规则备注：
 * 1. 订单完全由渠道方支付：deductionAmount=totalPay
 * 2. 订单完全由叮当支付：deductionAmount=0
 * 3. 订单部分由渠道方支付：deductionAmount=渠道支付金额，totalPay=deductionAmount+hadPay
 * 所有金额字段单位均为：分
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderPushRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 三方订单id（必填，长度最大60）
     */
    private String thirdpartyOrderId;

    /**
     * 三方用户id（必填，长度最大10）
     */
    private String thirdUserId;

    /**
     * 叮当店铺id（必填）
     */
    private Long pharmacyId;

    /**
     * 商品总价格（必填，单位：分）
     */
    private Long totalPrice;

    /**
     * 支付总金额（必填，单位：分）
     * 计算公式：totalPay = totalPrice + deliverPay = hadPay + deductionAmount
     */
    private Long totalPay;

    /**
     * 三方渠道支付金额（必填，单位：分）
     */
    private Long deductionAmount;

    /**
     * 现金支付金额（叮当支付金额，必填，单位：分）
     */
    private Long hadPay;

    /**
     * 运费（必填，单位：分）
     */
    private Long deliverPay;

    /**
     * 下单人手机号（必填，长度最大20）
     */
    private String mobile;

    /**
     * 下单人所在城市（必填，长度最大20）
     */
    private String city;

    /**
     * 处方图片url（非必填，长度最大120）
     * 支持格式：jpg、png、pdf，多个处方以英文逗号分隔
     */
    private String diagnosisUrl;

    /**
     * 发票类型（非必填）1=企业 2=个人
     */
    private Integer invoiceType;

    /**
     * 发票抬头（非必填，长度最大100）
     */
    private String invoiceTitle;

    /**
     * 发票邮箱地址（非必填，长度最大100）
     */
    private String userEmail;

    /**
     * 企业发票税号（非必填，长度最大100）
     */
    private String userTaxNum;

    /**
     * 支付交易号（非必填，长度最大80）
     */
    private String payTradeNo;

    /**
     * 互联网医院名称（非必填，长度最大100）
     */
    private String hospitalName;

    /**
     * 订单明细列表（必填）
     */
    private List<OrderItem> thirdpartyOrderItems;

    /**
     * 收货地址明细（必填）
     */
    private OrderAddress thirdpartyOrderAddress;

    /**
     * 订单明细实体
     * 对应 thirdpartyOrderItems 列表的单个元素
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItem implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 商品skuId（必填）
         */
        private Long skuId;

        /**
         * 购买数量（必填）
         */
        private Integer quantity;

        /**
         * 商品价格（必填，单位：分）
         */
        private Integer price;
    }

    /**
     * 收货地址明细实体
     * 对应 thirdpartyOrderAddress 字段内容
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderAddress implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 详细收货地址（必填，长度最大120）
         */
        private String address;

        /**
         * 收货人手机号（必填，长度最大16）
         */
        private String mobile;

        /**
         * 收货地址经度（必填，长度最大30，百度坐标系）
         */
        private String longitude;

        /**
         * 收货地址纬度（必填，长度最大30，百度坐标系）
         */
        private String latitude;

        /**
         * 收货人姓名（必填，长度最大16）
         */
        private String name;
    }
}
