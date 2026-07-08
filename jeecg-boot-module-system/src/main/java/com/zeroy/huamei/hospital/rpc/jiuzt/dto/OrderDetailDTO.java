package com.zeroy.huamei.hospital.rpc.jiuzt.dto;

import lombok.Data;

/**
 * 查询订单详情返回对象
 * @author lty
 */
@Data
public class OrderDetailDTO {
    /**
     * 跳转类型 'h5',表示需要跳转h5; 'miniapp':需要跳小程序,
     */
    private String actionType;
    /**
     * 订单支付金额
     */
    private Double actualOrderAmount;
    /**
     * 倒计时截止时间
     */
    private String countDownEndTimeStr;
    /**
     * 倒计时毫秒
     */
    private String countDownMillisecond;
    /**
     * 倒计时秒数
     */
    private String countDownSeconds;
    /**
     * 倒计时类型枚举 0:取消,1:签收,2:完成
     */
    private Integer countDownType;
    /**
     * 倒计时类型
     */
    private String countDownTypeStr;
    /**
     * 订单金额
     */
    private Double orderAmount;
    /**
     * 订单号
     */
    private String orderCode;
    /**
     * 订单创建时间
     */
    private String orderCreateTimeStr;
    /**
     * 订单支付状态 0未支付 1待审核 2部分支付 3已支付
     */
    private Integer orderPaymentStatus;
    /**
     * 支付方式 1网上支付 2线下支付
     */
    private Integer orderPaymentType;
    /**
     * 订单状态--对应订单中心
     */
    private String orderStatus;
    /**
     * 订单状态 见备注
     */
    private String orderStatusStr;
    /**
     * 跳转地址
     */
    private String path;
    /**
     * 订单状态描述
     */
    private String statusDescribe;
    /**
     * 三方订单状态 0未支付 1已支付 2已关闭
     */
    private Integer thirdOrderPayStatus;
    /**
     * 三方订单状态描述
     */
    private String thirdOrderPayStatusStr;
    /**
     * 弹框提示语
     */
    private String toastText;





    /**
     * 跳转类型：跳转h5
     */
    public static final String ACTION_TYPE_H5 = "h5";
    /**
     * 跳转类型：跳转小程序
     */
    public static final String ACTION_TYPE_MINIAPP = "miniapp";
    /**
     * 倒计时状态：取消
     */
    public static final int COUNT_DOWN_TYPE_CANCEL = 0;
    /**
     * 倒计时状态：签收
     */
    public static final int COUNT_DOWN_TYPE_SIGN = 1;
    /**
     * 倒计时状态：完成
     */
    public static final int COUNT_DOWN_TYPE_FINISH = 2;
    /**
     * 订单支付状态：未支付
     */
    public static final int ORDER_PAYMENT_STATUS_UNPAID = 0;
    /**
     * 订单支付状态：待审核
     */
    public static final int ORDER_PAYMENT_STATUS_AUDIT = 1;
    /**
     * 订单支付状态：部分支付
     */
    public static final int ORDER_PAYMENT_STATUS_PART_PAY = 2;
    /**
     * 订单支付状态：已支付
     */
    public static final int ORDER_PAYMENT_STATUS_PAID = 3;
    /**
     * 支付方式：网上支付
     */
    public static final int ORDER_PAYMENT_TYPE_ONLINE = 1;
    /**
     * 支付方式：线下支付
     */
    public static final int ORDER_PAYMENT_TYPE_OFFLINE = 2;
    /**
     * 三方订单状态：未支付
     */
    public static final int THIRD_ORDER_PAY_STATUS_UNPAID = 0;
    /**
     * 三方订单状态：已支付
     */
    public static final int THIRD_ORDER_PAY_STATUS_PAID = 1;
    /**
     * 三方订单状态：已关闭
     */
    public static final int THIRD_ORDER_PAY_STATUS_CLOSED = 2;
}
