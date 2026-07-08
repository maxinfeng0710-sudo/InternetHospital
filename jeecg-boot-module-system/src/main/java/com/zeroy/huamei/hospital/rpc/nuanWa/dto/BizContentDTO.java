package com.zeroy.huamei.hospital.rpc.nuanWa.dto;

import com.alibaba.fastjson.JSON;
import com.zeroy.huamei.shop.entity.OrderGoods;
import com.zeroy.huamei.shop.entity.ShopOrder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class BizContentDTO {
    private String drugOrderDTOs;
    private String recordNo;

    public BizContentDTO(){}

    public BizContentDTO(String recordNo){
        this.recordNo = recordNo;
    }

    public BizContentDTO(ShopOrder order, List<OrderGoods> goodsList, BigDecimal amount){
        DrugOrderDTO drugOrder = new DrugOrderDTO(order, goodsList, amount);
        this.recordNo = order.getThirdPartyId();
        List<DrugOrderDTO> drugOrderDTOS = new ArrayList<>();
        drugOrderDTOS.add(drugOrder);
        this.drugOrderDTOs = JSON.toJSONString(drugOrderDTOS);
    }
}
