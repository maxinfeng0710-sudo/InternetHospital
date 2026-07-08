package com.zeroy.huamei.hospital.rpc.jiuzt.dto;

import lombok.Data;

import java.util.List;

/**
 * 标品查询返回对象
 * @author lty
 */
@Data
public class SpuDTO {
    /**
     * 生产厂家
     */
    private String medicalManufacturer;
    /**
     * 规格
     */
    private String medicalStandard;
    /**
     * 品牌Id
     */
    private String brandId;
    /**
     * 品牌名
     */
    private String brandName;
    /**
     * 批准文号
     */
    private String medicalApprovalNumber;
    /**
     * 商品名字
     */
    private String chineseName;
    /**
     * 商品类型: （0-中西成药，1=中药，2-器械，3-保健食品，4-食品百货，5-化妆品，6消毒用品，7-进口其他，8-原料药）
     */
    private String medicalProductType;
    /**
     * 商品类型描述(转字典以后)
     */
    private String medicalProductTypeDesc;
    /**
     * 药品通用名
     */
    private String medicalGeneralName;
    /**
     * 分类编码，例如QC02
     */
    private String categoryCode;
    /**
     * 分类名称，例如护具/护带
     */
    private String categoryName;
    /**
     * 1=处方药;2=OTC甲类;3=OTC乙类;4=其他;5=OTC甲类双跨;6=OTC乙类双跨
     */
    private String medicalType;
    /**
     * 药品类型（字典以后)
     */
    private String medicalTypeDesc;
    /**
     * 症状标签
     */
    private String medicalSymptom;
    /**
     * 是否疫情管控:0-否;1-是
     */
    private String yiqingFlag;
    /**
     * 计量单位名称
     */
    private String calculationUnitName;
    /**
     * 疾病标签
     */
    private String medicalDisease;
    /**
     * 剂型
     */
    private String medicalPotionType;
    /**
     * 医药处方药属性（0单轨处方药 1双轨处方药）
     */
    private String medicalOtcType;
    /**
     * 医药处方药属性转字典
     */
    private String medicalOtcTypeDesc;
    /**
     * 药品服用方法计量单位名称
     */
    private String administration;
    /**
     * 药品服用方法计量单位名称描述
     */
    private String administrationDesc;
    /**
     * 商品条形码
     */
    private String barCode;
    /**
     * 药品单次用量（specification 药品用量）
     */
    private Integer consumption;
    /**
     * 药品单次用量（specification 药品用量）单位
     */
    private String consumptionUnit;
    /**
     * 药品单次用量单位描述
     */
    private String consumptionUnitDesc;
    /**
     * 服用频次
     */
    private String dayFrequency;
    /**
     * 商品图片集合
     */
    private List<ProductMediaDTO> imageList;


    public interface MedicalProductType{
        /**
         * 中西成药
         */
        String CHINESE_AND_WESTERN_PATENT_MEDICINE = "0";
        /**
         * 中药
         */
        String CHINESE_MEDICINE = "1";
        /**
         * 器械
         */
        String APPARATUS = "2";
        /**
         * 保健食品
         */
        String HEALTH_CARE_FOOD = "3";
        /**
         * 食品百货
         */
        String FOOD_STORE = "4";
        /**
         * 化妆品
         */
        String COSMETIC = "5";
        /**
         * 消毒用品
         */
        String DISINFECTANT = "6";
        /**
         * 进口其他
         */
        String OTHER_IMPORT = "7";
        /**
         * 原料药
         */
        String DRUG_SUBSTANCE = "8";
    }

    public interface MedicalType{
        /**
         * 处方药
         */
        String PRESCRIPTION = "1";
        /**
         * OTC甲类
         */
        String OTC_CLASS_A= "2";
        /**
         * OTC乙类
         */
        String OTC_CLASS_B = "3";
        /**
         * 其他
         */
        String OTHER = "4";
        /**
         * OTC甲类双跨
         */
        String OTC_CLASS_A_DOUBLE_SPAN = "5";
        /**
         * OTC乙类双跨
         */
        String OTC_CLASS_B_DOUBLE_SPAN = "6";
    }

    /**
     * 疫情管控
     */
    public static final String YI_QING_FLAG_YES = "1";
    /**
     * 非疫情管控
     */
    public static final String YI_QING_FLAG_NO = "0";
    /**
     * 医药处方药属性：单轨处方药
     */
    public static final String MEDICAL_OTC_TYPE_SINGLE = "0";
    /**
     * 医药处方药属性：双轨处方药
     */
    public static final String MEDICAL_OTC_TYPE_DOUBLE = "1";
}
