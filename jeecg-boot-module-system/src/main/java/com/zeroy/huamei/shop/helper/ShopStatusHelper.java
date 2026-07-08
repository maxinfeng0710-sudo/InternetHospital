package com.zeroy.huamei.shop.helper;

import com.zeroy.huamei.shop.entity.ShopOrder;

public class ShopStatusHelper {
    // 状态：
    // 1-未支付
    // 2-配货中
    // 3-配送中
    // 8-已完成
    // 9-已取消（支付超时或快递退回）
    // 10-已退款
    // 15-退款中
    private static final int STATUS_UNPAID = 1;
    private static final int STATUS_PREPARE = 2;
    private static final int STATUS_DELIVERY = 3;
    private static final int STATUS_FINISH = 8;
    private static final int STATUS_CANCEL = 9;
    private static final int STATUS_REFUND = 10;
    private static final int STATUS_FIFTEEN = 15;

    public static Integer calcOrderStatus(Integer status, Integer deliveryStatus) {
        if (status == null || deliveryStatus == null) {
            return null;
        }
        Integer orderStatus = null;
        if (status == ShopOrder.STATUS_UNPAID) {
            orderStatus = ShopStatusHelper.STATUS_UNPAID;
        } else if (status == ShopOrder.STATUS_REFUND) {
            orderStatus = ShopStatusHelper.STATUS_REFUND;
        } else if (status == ShopOrder.STATUS_EXPIRE) {
            orderStatus = ShopStatusHelper.STATUS_CANCEL;
        } else if (status == ShopOrder.STATUS_FIFTEEN) {
            orderStatus = ShopStatusHelper.STATUS_FIFTEEN;
        } else {
            if (deliveryStatus == ShopOrder.DELIVERY_STATUS_WAITING) {
                orderStatus = ShopStatusHelper.STATUS_PREPARE;
            } else if (deliveryStatus == ShopOrder.DELIVERY_STATUS_DISPENSING) {
                orderStatus = ShopStatusHelper.STATUS_DELIVERY;
            } else if (deliveryStatus == ShopOrder.DELIVERY_STATUS_SEND_BACK) {
                orderStatus = ShopStatusHelper.STATUS_CANCEL;
            } else if (deliveryStatus == ShopOrder.DELIVERY_STATUS_SEND_POST) {
                orderStatus = ShopStatusHelper.STATUS_FINISH;
            }
        }
        return orderStatus;
    }
}
