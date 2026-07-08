package com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang.common;

import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.shop.entity.OrderGoods;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class YaoAnKangMedicationDTO {
    // 数量
    private Integer count;
    // 单价
    private BigDecimal price;
    // 商品通用名
    private String generalName;
    // 规格
    private String spec;

    public YaoAnKangMedicationDTO(){}

    public YaoAnKangMedicationDTO(OrderGoods good){
        this.count = good.getGoodsCount();
        this.price = good.getGoodsPrice();
        JSONObject extraInfo = JSONObject.parseObject(good.getGoodsExtraInfo());
        this.spec = extraInfo.getString("spec");
        this.generalName = extraInfo.getString("generalName");
    }

    public YaoAnKangMedicationDTO(ChinesePrescriptionItem item, CodexBase codexBase){
        this.count = item.getWeight().intValue();
        this.price = item.getRetailPrice();
        this.spec = codexBase.getSpec();
        this.generalName = codexBase.getGeneralName();
    }

    public YaoAnKangMedicationDTO(WesternPrescriptionItem item, CodexBase codexBase){
        this.count = item.getTotalDose().intValue();
        this.price = item.getRetailPrice();
        this.spec = codexBase.getSpec();
        this.generalName = codexBase.getGeneralName();
    }
}
