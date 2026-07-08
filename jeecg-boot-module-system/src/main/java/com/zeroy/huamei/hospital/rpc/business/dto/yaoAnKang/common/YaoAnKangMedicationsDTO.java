package com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang.common;

import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import lombok.Data;

@Data
public class YaoAnKangMedicationsDTO {
    // 药品订单号(购药才会有)
    private String drugOrderId;
    // 数量
    private Integer count;
    // 厂商
    private String factory;
    // 通用名
    private String name;
    // 商品名称
    private String productName;
    // 用法用量
    private String remark;
    // 是否为处方药
    private Boolean rx;
    // 规格
    private String spec;

    public YaoAnKangMedicationsDTO(){}

    public YaoAnKangMedicationsDTO(WesternPrescriptionItem item, CodexBase base){
        this.drugOrderId = item.getPrescriptionId().toString();
        this.count = item.getTotalDose().intValue();
        this.factory = base.getProductArea();
        this.name = base.getGeneralName();
        this.remark = item.getWayTo() + " " + item.getSecondaryDose().stripTrailingZeros().toPlainString() + (item.getDoseUnit()==null?"":item.getDoseUnit());
        this.spec = base.getSpec();
    }

    public YaoAnKangMedicationsDTO(WesternPrescriptionItem item,
                                   CodexBase base,
                                   String chineseName,
                                   Boolean rx){
        this.drugOrderId = item.getPrescriptionId().toString();
        this.count = item.getTotalDose().intValue();
        this.factory = base.getProductArea();
        this.name = base.getGeneralName();
        this.productName = chineseName;
        this.remark = item.getWayTo() + " " + item.getSecondaryDose().stripTrailingZeros().toPlainString() + (item.getDoseUnit()==null?"":item.getDoseUnit());
        this.rx = rx;
        this.spec = base.getSpec();
    }

    public YaoAnKangMedicationsDTO(ChinesePrescriptionItem item, CodexBase base){
        this.drugOrderId = item.getPrescriptionId().toString();
        this.count = item.getWeight().intValue();
        this.factory = base.getProductArea();
        this.name = base.getGeneralName();
        this.productName = base.getGeneralName();
        this.spec = base.getSpec();
    }
}
