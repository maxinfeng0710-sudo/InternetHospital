package com.zeroy.huamei.shop.vo;

import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.helper.ShopStatusHelper;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class ShopOrderListVO {

    List<ShopOrderCommonInfo> list;

    public ShopOrderListVO(){}

    public ShopOrderListVO(List<ShopOrder> order){
        this.list = order.stream().map(ShopOrderCommonInfo::new).collect(Collectors.toList());
    }

    public static class ShopOrderCommonInfo {
        public Integer id;
        public Date createTime;
        public Integer count;
        public BigDecimal totalAmount;
        public Integer status;

        public ShopOrderCommonInfo(){}
        public ShopOrderCommonInfo(ShopOrder order){
            this.id = order.getId();
            this.createTime = order.getCreateTime();
            this.totalAmount = order.getTotalAmount();
            this.status = ShopStatusHelper.calcOrderStatus(order.getStatus(), order.getDeliveryStatus());
        }
    }
}

