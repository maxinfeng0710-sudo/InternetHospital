package com.zeroy.huamei.hospital.codex.entity;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.codex.excel.CodexJiuztExcel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

/**
 * @Description: 九州通药品信息表
 * @Author: lty
 * @Date: 2022-09-13
 */
@Data
@TableName(value = "zeroy_codex_jiuzt",
        excludeProperty = {"generalName",
                "customNo",
                "productArea",
                "approvalNumber",
                "spec",
                "source",
                "createTime",
                "updateTime",
                "medicinalType",
                "isEnabled",
                "isUpload",
                "price",
                "stock",
                "menuId"})
@ApiModel(value = "zeroy_codex_jiuzt对象", description = "九州通药品信息表")
public class CodexJiuzt extends CodexBase implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @Excel(name = "ID", width = 15)
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 九州通标品唯一标识
     */
    @Excel(name = "code", width = 20)
    @ApiModelProperty(value = "code")
    private String code;
    /**
     * 药品基础表ID
     */
    @ApiModelProperty(value = "药品基础表ID")
    private Long baseId;
    /**
     * 品牌id
     */
    @ApiModelProperty(value = "品牌id")
    private String brandId;
    /**
     * 品牌名
     */
    @Excel(name = "品牌名", width = 20)
    @ApiModelProperty(value = "品牌名")
    private String brandName;
    /**
     * 商品名字
     */
    @Excel(name = "商品名字", width = 20)
    @ApiModelProperty(value = "商品名字")
    private String chineseName;
    /**
     * 商品类型:
     * 0-中西成药，1=中药，2-器械，3-保健食品，4-食品百货，5-化妆品，6消毒用品，7-进口其他，8-原料药
     */
    @ApiModelProperty(value = "商品类型:")
    private Integer medicalProductType;
    /**
     * 商品类型描述(转字典以后)
     */
    @ApiModelProperty(value = "商品类型描述")
    private String medicalProductTypeDesc;
    /**
     * 分类编码
     */
    @ApiModelProperty(value = "分类编码")
    private String categoryCode;
    /**
     * 分类名称
     */
    @ApiModelProperty(value = "分类名称")
    private String categoryName;
    /**
     * 1=处方药;2=OTC甲类;3=OTC乙类;4=其他;5=OTC甲类双跨;6=OTC乙类双跨
     */
    @ApiModelProperty(value = "药品类型")
    @Excel(name = "药品类型", width = 20, dicCode = "codex_medical_type")
    private Integer medicalType;
    /**
     * 药品类型描述
     */
    @ApiModelProperty(value = "药品类型描述")
    private String medicalTypeDesc;
    /**
     * 症状标签
     */
    @ApiModelProperty(value = "症状标签")
    private String medicalSymptom;
    /**
     * 是否疫情管控:0-否;1-是
     */
    @ApiModelProperty(value = "是否疫情管控:0-否;1-是")
    private Integer yiqingFlag;
    /**
     * 计量单位名称
     */
    @ApiModelProperty(value = "计量单位名称")
    private String calculationUnitName;
    /**
     * 疾病标签
     */
    @ApiModelProperty(value = "疾病标签")
    private String medicalDisease;
    /**
     * 剂型
     */
    @ApiModelProperty(value = "剂型")
    private Integer medicalPotionType;
    /**
     * 剂型描述
     */
    @ApiModelProperty(value = "剂型描述")
    private String medicalPotionTypeDesc;
    /**
     * 医药处方药属性（0单轨处方药 1双轨处方药）
     */
    @ApiModelProperty(value = "医药处方药属性")
    private Integer medicalOtcType;
    /**
     * 医药处方药属性转字典
     */
    @ApiModelProperty(value = "医药处方药属性转字典")
    private String medicalOtcTypeDesc;
    /**
     * 药品服用方法计量单位名称
     */
    @ApiModelProperty(value = "药品服用方法计量单位名称")
    private String administration;
    /**
     * 药品服用方法计量单位名称描述
     */
    @ApiModelProperty(value = "药品服用方法计量单位名称描述")
    private String administrationDesc;
    /**
     * 商品条形码
     */
    @ApiModelProperty(value = "商品条形码")
    private String barCode;
    /**
     * 药品单次用量（specification 药品用量）
     */
    @ApiModelProperty(value = "药品单次用量")
    private String consumption;
    /**
     * 药品单次用量（specification 药品用量）单位
     */
    @ApiModelProperty(value = "药品单次用量（specification 药品用量）单位")
    private String consumptionUnit;
    /**
     * 药品单次用量单位描述
     */
    @ApiModelProperty(value = "药品单次用量单位描述")
    private String consumptionUnitDesc;
    /**
     * 服用频次
     */
    @ApiModelProperty(value = "服用频次")
    private Integer dayFrequency;
    /**
     * 商品形式
     */
    @ApiModelProperty(value = "商品形式")
    private String commodityForm;
    /**
     * 一级分类
     */
    @ApiModelProperty(value = "一级分类")
    private String firstClassification;
    /**
     * 二级分类
     */
    @ApiModelProperty(value = "二级分类")
    private String secondClassification;
    /**
     * 三级分类
     */
    @ApiModelProperty(value = "三级分类")
    private String thirdClassification;
    /**
     * 总量
     */
    @ApiModelProperty(value = "总量")
    private String totalDose;
    /**
     * 单位
     */
    @ApiModelProperty(value = "单位")
    private String packingUnit;

    public CodexJiuzt() {
    }

    public CodexJiuzt(JSONObject json) {
        this.code = json.getString("code");
        this.brandId = json.getString("brandId");
        this.brandName = json.getString("brandName");
        this.medicalProductType = json.getInteger("medicalProductType");
        this.medicalProductTypeDesc = json.getString("medicalProductTypeDesc");
        this.categoryCode = json.getString("categoryCode");
        this.categoryName = json.getString("categoryName");
        this.chineseName = json.getString("chineseName");
        this.medicalType = json.getInteger("medicalType");
        this.medicalTypeDesc = json.getString("medicalTypeDesc");
        this.medicalSymptom = json.getString("medicalSymptom");
        this.yiqingFlag = json.getInteger("yiqingFlag");
        this.calculationUnitName = json.getString("calculationUnitName");
        this.medicalDisease = json.getString("medicalDisease");
        this.medicalPotionType = json.getInteger("medicalPotionType");
        this.medicalPotionTypeDesc = json.getString("medicalPotionTypeDesc");
        this.medicalOtcType = json.getInteger("medicalOtcType");
        this.medicalOtcTypeDesc = json.getString("medicalOtcTypeDesc");
        this.administration = json.getString("administration");
        this.administrationDesc = json.getString("administrationDesc");
        this.barCode = json.getString("barCode");
        this.consumption = json.getString("consumption");
        this.consumptionUnit = json.getString("consumptionUnit");
        this.consumptionUnitDesc = json.getString("consumptionUnitDesc");
        this.dayFrequency = json.getInteger("dayFrequency");
        this.totalDose = json.getString("totalDose");
        this.packingUnit = json.getString("packingUnitDesc");
        super.setGeneralName(json.getString("medicalGeneralName"));
        super.setCustomNo(json.getString("categoryId"));
        super.setProductArea(json.getString("medicalManufacturer"));
        super.setApprovalNumber(json.getString("medicalApprovalNumber"));
        super.setSpec(json.getString("medicalStandard"));
        super.setSource(CodexBase.SOURCE_JIUZT);
        super.setMedicinalType(2);
        super.setIsEnabled(true);
    }

    public CodexJiuzt(CodexJiuztExcel excel) {
        this.code = excel.getCode();
        this.chineseName = excel.getChineseName();
        this.commodityForm = excel.getCommodityForm();
        this.firstClassification = excel.getFirstClassification();
        this.secondClassification = excel.getSecondClassification();
        this.thirdClassification = excel.getThirdClassification();
        this.brandName = excel.getBrandName();
        this.medicalType = excel.getMedicalType();
        if (this.medicalType != null) {
            MedicalTypeEnum medicalType = MedicalTypeEnum.get(this.medicalType);
            this.medicalTypeDesc = medicalType.getDesc();
        }
        this.medicalOtcType = excel.getMedicalOtcType();
        if (this.medicalOtcType != null) {
            MedicalOtcTypeEnum medicalOtcType = MedicalOtcTypeEnum.get(this.medicalOtcType);
            this.medicalOtcTypeDesc = medicalOtcType.getDesc();
        }
        super.setGeneralName(excel.getGeneralName());
        super.setProductArea(excel.getProductArea());
        super.setApprovalNumber(excel.getApprovalNumber());
        super.setSpec(excel.getSpec());
    }

    public void setBase(CodexBase base) {
        super.setId(base.getId());
        super.setGeneralName(base.getGeneralName());
        super.setCustomNo(base.getCustomNo());
        super.setProductArea(base.getProductArea());
        super.setApprovalNumber(base.getApprovalNumber());
        super.setSpec(base.getSpec());
        super.setSource(base.getSource());
        super.setCreateTime(base.getCreateTime());
        super.setUpdateTime(base.getUpdateTime());
        super.setMedicinalType(base.getMedicinalType());
        super.setIsEnabled(base.getIsEnabled());
    }

    public enum MedicalOtcTypeEnum {
        SINGLE_TRACK_PRESCRIPTION(0, "单轨处方药"),
        DOUBLE_TRACK_PRESCRIPTION(1, "双轨处方药"),
        ;

        MedicalOtcTypeEnum(int _code, String _desc) {
            this.code = _code;
            this.desc = _desc;
        }

        private int code;
        private String desc;

        public static MedicalOtcTypeEnum get(int code) {
            for (MedicalOtcTypeEnum value : MedicalOtcTypeEnum.values()) {
                if (value.code == code) {
                    return value;
                }
            }
            return null;
        }

        public String getDesc() {
            return this.desc;
        }
    }

    public enum MedicalTypeEnum {
        PRESCRIPTION(1, "处方药"),
        OTC_A(2, "OTC甲类"),
        OTC_B(3, "OTC乙类"),
        OTHER(4, "其他"),
        OTC_A_DOUBLE_SPAN(5, "OTC甲类双跨"),
        OTC_B_DOUBLE_SPAN(6, "OTC乙类双跨"),
        ;

        MedicalTypeEnum(int _code, String _desc) {
            this.code = _code;
            this.desc = _desc;
        }

        private int code;
        private String desc;

        public static MedicalTypeEnum get(int code) {
            for (MedicalTypeEnum value : MedicalTypeEnum.values()) {
                if (value.code == code) {
                    return value;
                }
            }
            return null;
        }

        public int getCode() {
            return this.code;
        }

        public String getDesc() {
            return this.desc;
        }
    }
}
