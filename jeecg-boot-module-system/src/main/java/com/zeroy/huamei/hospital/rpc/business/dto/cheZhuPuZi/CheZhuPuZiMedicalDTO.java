package com.zeroy.huamei.hospital.rpc.business.dto.cheZhuPuZi;

import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.shop.entity.OrderGoods;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CheZhuPuZiMedicalDTO {
    // 商品名
    private String chineseName;
    // 通用名
    private String generalName;
    // 规格
    private String spec;
    // 数量
    private Integer count;
    // 单价
    private BigDecimal unitPrice;

    public CheZhuPuZiMedicalDTO(){}

    public CheZhuPuZiMedicalDTO(OrderGoods good){
        this.chineseName = good.getGoodsName();
        JSONObject extraInfo = JSONObject.parseObject(good.getGoodsExtraInfo());
        this.spec = extraInfo.getString("spec");
        this.generalName = extraInfo.getString("generalName");
        this.count = good.getGoodsCount();
        this.unitPrice = good.getGoodsPrice();
    }

    public CheZhuPuZiMedicalDTO(ChinesePrescriptionItem item, CodexBase codexBase){
        this.count = item.getWeight().intValue();
        this.unitPrice = item.getRetailPrice();
        this.spec = codexBase.getSpec();
        this.chineseName = codexBase.getGeneralName();
        this.generalName = codexBase.getGeneralName();
    }

    public CheZhuPuZiMedicalDTO(WesternPrescriptionItem item, CodexBase codexBase){
        this.count = item.getTotalDose().intValue();
        this.unitPrice = item.getRetailPrice();
        this.spec = codexBase.getSpec();
        this.chineseName = codexBase.getGeneralName();
        this.generalName = codexBase.getGeneralName();
    }
}
