package com.zeroy.huamei.hospital.rpc.nuanWa.dto;

import com.zeroy.huamei.shop.entity.OrderGoods;
import com.zeroy.huamei.shop.entity.ShopOrder;
import lombok.Data;

import java.util.List;

// 暖哇报销传参对象
@Data
public class NuanWaReimbursementDTO extends BaseDTO{

    private String bizContent;

    public NuanWaReimbursementDTO(){}

    public NuanWaReimbursementDTO(ShopOrder order, List<OrderGoods> goodsList){

    }
}
