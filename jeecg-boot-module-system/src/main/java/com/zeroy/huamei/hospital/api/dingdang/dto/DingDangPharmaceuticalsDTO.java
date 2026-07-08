package com.zeroy.huamei.hospital.api.dingdang.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import java.math.BigDecimal;
@Data
@ApiModel(value = "叮当药品", description = "叮当药品")
public class DingDangPharmaceuticalsDTO {
    //药品编码
    private String code;
    //商品分类
    private String customNo;
    //商品名
    private String chineseName;
    //通用名
    private String generalName;
    //剂型
    private String medicalPotionType;
    //规格
    private String spec;
    //拆零单位
    private String consumptionUnit;
    //整包装单位
    private String packingUnit;
    //是否阴凉
    private String needColdStorage;
    //是否冷藏
    private String needRefrigeratedStorage;
    //凭处方
    private String isPrescription;
    //是否中药饮片
    private String isChineseMedicine;
    //生产厂家
    private String productArea;
    //批准文号
    private String approvalNumber;
    //库存
    private BigDecimal stock;
    //销售价
    private BigDecimal price;
    //限制级抗生素
    private String isRestrictedGradeAntibiotics;
    //状态：1、上架 2、下架
    private String state;
    //用药方法：例（口服、外用）
    private String wayTo;
    //用药频次：例（一天一次）
    private String useFrequency;
    //每次剂量：数字
    private String eachDose;
    //用药天数：数字
    private String days;
    //药品图片
    private String picture;

    //menuId
    private String menuId;
    // 全参构造方法
    public DingDangPharmaceuticalsDTO(String code, String customNo, String chineseName, String generalName,
                                         String medicalPotionType, String spec, String consumptionUnit,
                                         String packingUnit, String needColdStorage, String needRefrigeratedStorage,
                                         String isPrescription, String isChineseMedicine, String productArea,
                                         String approvalNumber, BigDecimal stock, BigDecimal price, String wayTo,
                                         String useFrequency, String eachDose, String days,
                                         String isRestrictedGradeAntibiotics,String picture,String state,String menuId) {
        this.code = code;
        this.customNo = customNo;
        this.chineseName = chineseName;
        this.generalName = generalName;
        this.medicalPotionType = medicalPotionType;
        this.spec = spec;
        this.consumptionUnit = consumptionUnit;
        this.packingUnit = packingUnit;
        this.needColdStorage = needColdStorage;
        this.needRefrigeratedStorage = needRefrigeratedStorage;
        this.isPrescription = isPrescription;
        this.isChineseMedicine = isChineseMedicine;
        this.productArea = productArea;
        this.approvalNumber = approvalNumber;
        this.stock = stock;
        this.price = price;
        this.wayTo = wayTo;
        this.useFrequency = useFrequency;
        this.eachDose = eachDose;
        this.days = days;
        this.isRestrictedGradeAntibiotics = isRestrictedGradeAntibiotics;
        this.picture = picture;
        this.state = state;
        this.menuId = menuId;
    }
}