package com.zeroy.huamei.hospital.rpc.jiuzt.query;

import lombok.Data;

/**
 * 药品信息
 * @author lty
 */
@Data
public class DrugQuery {
    /**
     * 药品编码
     */
    private String drugCode;
    /**
     * 用药天数
     */
    private String drugDaysSupply;
    /**
     * 药品剂型：（如：胶囊/糖衣/片剂/丸剂/口服液）
     */
    private Integer drugDosageForm;
    /**
     * 处方药品名称
     */
    private String drugName;
    /**
     * 医生开药的数量
     */
    private String drugQty;
    /**
     * 处方上开药的数量单位（如：片/盒）
     */
    private String drugQtyUnit;
    /**
     * 处方给药途径（如：口服/外用）
     */
    private String drugRoute;
    /**
     * 药品单价（默认单位：元）
     */
    private String drugUnitPrice;
    /**
     * 药品单位属性（最小单位传1 包装单位传2）
     */
    private String drugUnitAttr;
    /**
     * 药品频次（如：1天2次）
     */
    private String medicationFrequency;
    /**
     * 一次用量 （如：3粒/片）
     */
    private String onceDose;
    /**
     * 一次用量单位 （如：g/mg）
     */
    private String onceUnit;
}
