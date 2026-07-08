package com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import java.math.BigDecimal;

@Data
@ApiModel(value = "京东药品", description = "京东药品")
public class JingDongPharmaceuticalsDTO {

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


    //用药方法：例（口服、外用）
    private String wayTo;

    //用药频次：例（一天一次）
    private String useFrequency;

    //每次剂量：数字
    private String eachDose;

    //用药天数：数字
    private String days;
}
