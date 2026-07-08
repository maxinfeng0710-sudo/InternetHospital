package com.zeroy.huamei.hospital.rpc.nuanWa.dto;

import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.shop.entity.OrderGoods;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DrugDTO {
    private String drugCommonName;
    private String drugProductName;
    private String drugSpecifications;
    private BigDecimal drugNum;

    public DrugDTO(){}

    public DrugDTO(OrderGoods goods){
        this.drugProductName = goods.getGoodsName();
        this.drugCommonName = goods.getCodexBase().getGeneralName();
        this.drugSpecifications = goods.getCodexBase().getSpec();
        this.drugNum = new BigDecimal(goods.getGoodsCount());
    }

    public DrugDTO(CodexBase codexBase, WesternPrescriptionItem item, String drugProductName){
        this.drugProductName = drugProductName;
        this.drugCommonName = codexBase.getGeneralName();
        this.drugSpecifications = codexBase.getSpec();
        this.drugNum = item.getTotalDose();
    }

    public DrugDTO(CodexBase codexBase, ChinesePrescriptionItem item, String drugProductName){
        this.drugProductName = drugProductName;
        this.drugCommonName = codexBase.getGeneralName();
        this.drugSpecifications = codexBase.getSpec();
        this.drugNum = item.getWeight();
    }
}
