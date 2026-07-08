package com.zeroy.huamei.hospital.rpc.nuanWa.dto;

import cn.hutool.core.date.DateUtil;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.shop.entity.OrderGoods;
import com.zeroy.huamei.shop.entity.ShopOrder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class DrugOrderDTO {
    private String thirdOrderNo;
    private String type;
    private String orderDate;
    private List<DrugDTO> drugDTOs;
    private String totalPaymentAmount;
    private String reimbursementAmount;

    private static final String TYPE_SHOP = "SHOPPING";
    private static final String TYPE_QUOTE = "CONSULTATION";

    public DrugOrderDTO(){}

    public DrugOrderDTO(Prescription prescription, BigDecimal amount){
        this.thirdOrderNo = prescription.getId().toString();
        this.type = TYPE_QUOTE;
        this.orderDate = DateUtil.formatDateTime(prescription.getCreateTime());
        this.totalPaymentAmount = prescription.getTotalPrice().toString();
        this.reimbursementAmount = amount.toString();
        this.drugDTOs = new ArrayList<>();
    }

    public DrugOrderDTO(ShopOrder order, List<OrderGoods> goodsList, BigDecimal amount){
        this.thirdOrderNo = order.getId().toString();
        this.type = TYPE_SHOP;
        this.orderDate = DateUtil.formatDateTime(order.getCreateTime());
        this.totalPaymentAmount = order.getTotalAmount().toString();
        this.totalPaymentAmount = order.getGoodsAmount().toString();
        this.reimbursementAmount = amount.toString();
        this.drugDTOs = goodsList.stream().map(DrugDTO::new).collect(Collectors.toList());
    }
}
