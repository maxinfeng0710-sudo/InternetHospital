package com.zeroy.huamei.hospital.prescription.dto;

import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.shop.entity.OrderGoods;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ItemsDTO {
    private Long codexId;
    private String name;
    // 零售价
    private BigDecimal retailPrice;
    // 总价
    private BigDecimal totalPrice;
    // 总数
    private BigDecimal totalDose;
    // 规格
    private String spec;

    public ItemsDTO(){}

    public ItemsDTO(ChinesePrescriptionItem item) {
        this.codexId = item.getCodexId();
        this.retailPrice = item.getRetailPrice();
        this.totalPrice = item.getTotalPrice();
        this.totalDose = item.getWeight();
    }

    public ItemsDTO(WesternPrescriptionItem item) {
        this.codexId = item.getCodexId();
        this.retailPrice = item.getRetailPrice();
        this.totalPrice = item.getTotalPrice();
        this.totalDose = item.getTotalDose();
    }

    public ItemsDTO(OrderGoods item) {
        this.codexId = Long.parseLong(item.getBizId());
        this.retailPrice = item.getGoodsPrice();
        this.totalPrice = item.getTotalPrice();
        this.totalDose = new BigDecimal(item.getGoodsCount());
        this.name = item.getGoodsName();
    }

    public void setBaseInfo(CodexBase codexBase) {
        this.name = codexBase.getGeneralName();
        this.spec = codexBase.getSpec();
    }
}
