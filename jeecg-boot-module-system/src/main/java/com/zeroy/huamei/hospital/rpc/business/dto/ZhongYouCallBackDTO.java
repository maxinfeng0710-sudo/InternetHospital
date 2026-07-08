package com.zeroy.huamei.hospital.rpc.business.dto;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.shop.entity.OrderGoods;
import com.zeroy.huamei.shop.entity.ShopOrder;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ZhongYouCallBackDTO {
    // 三方订单ID
    private String orderId;
    // 处方支付时间
    private String serviceStartDate;
    // 配送完成时间
    private String serviceEndDate;
    // 药物名称  1、药物名称 2、药物名称
    private String bugMedc;
    // 金额总计 含运费
    private String bugCost;
    // 09  预约成功 05  已完结
    private String orderStatus;
    // 09  预约成功 05  已完结
    private String orderStatusName;


    public String toJSONString() {
        return JSONObject.toJSONString(this);
    }

    public ZhongYouCallBackDTO() {}

    public ZhongYouCallBackDTO(QuoteInterrogation interrogation,
                               HuameiOrder order,
                               List<CodexBase> items,
                               Date sendPostTime) {
        this.orderId = interrogation.getThirdPartyId();
        this.serviceStartDate = DateUtil.formatDateTime(order.getPayTime());
        this.bugCost = order.getTotalAmount().toString();
        this.bugMedc = "";
        for (int i = 0; i < items.size(); i++) {
            CodexBase item = items.get(i);
            if (i != 0) {
                this.bugMedc += " ";
            }
            this.bugMedc += (i+1);
            this.bugMedc += "、" + item.getGeneralName();
        }
        if (sendPostTime != null) {
            this.serviceEndDate = DateUtil.formatDateTime(sendPostTime);
            this.orderStatus = "05";
            this.orderStatusName = "已完结";
        } else {
            this.orderStatus = "09";
            this.orderStatusName = "预约成功";
        }
    }

    public ZhongYouCallBackDTO(ShopOrder shopOrder,
                               List<OrderGoods> items,
                               Date sendPostTime) {
        this.orderId = shopOrder.getThirdPartyId();
        this.serviceStartDate = DateUtil.formatDateTime(shopOrder.getPayTime());
        this.bugCost = shopOrder.getTotalAmount().toString();
        this.bugMedc = "";
        for (int i = 0; i < items.size(); i++) {
            OrderGoods item = items.get(i);
            if (i != 0) {
                this.bugMedc += " ";
            }
            this.bugMedc += (i+1);
            this.bugMedc += "、" + item.getGoodsName();
        }
        if (sendPostTime != null) {
            this.serviceEndDate = DateUtil.formatDateTime(sendPostTime);
            this.orderStatus = "05";
            this.orderStatusName = "已完结";
        } else {
            this.orderStatus = "09";
            this.orderStatusName = "预约成功";
        }
    }
}
