package com.zeroy.huamei.hospital.codex.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.codex.excel.CodexYfExcel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;
import java.util.List;

/**
 * @Description: 益丰药品信息表
 * @Author: qyw
 * @Date: 2024-03-11
 */
@Data
@TableName(value = "zeroy_codex_yf",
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
@ApiModel(value = "zeroy_codex_yf对象", description = "益丰药品信息表")
public class CodexYf extends CodexBase implements Serializable {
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
     * 标品唯一标识
     */
    @Excel(name = "code", width = 20)
    @ApiModelProperty(value = "code")
    private String code;
    /**
     * 药品基础表ID
     */
    @ApiModelProperty(value = "药品基础表ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long baseId;
    /**
     * 商品名字
     */
    @Excel(name = "商品名字", width = 20)
    @ApiModelProperty(value = "商品名字")
    private String chineseName;
    /**
     * 剂型
     */
    @ApiModelProperty(value = "剂型：片剂")
    private String medicalPotionType;
    /**
     * 单位
     */
    @ApiModelProperty(value = "单位：盒")
    private String packingUnit;
    /**
     * 药品单次用量（specification 药品用量）单位
     */
    @ApiModelProperty(value = "药品单次用量单位：mg")
    private String consumptionUnit;
    /**
     * 需要阴凉存储（8-20℃）
     */
    @ApiModelProperty(value = "需要阴凉存储（8-20℃）")
    private Boolean needColdStorage;
    /**
     * 需要冷藏存储（0-8℃）
     */
    @ApiModelProperty(value = "需要冷藏存储（0-8℃）")
    private Boolean needRefrigeratedStorage;
    /**
     * 是否处方药
     */
    @ApiModelProperty(value = "是否处方药")
    private Boolean isPrescription;


    /**
     * 状态：1、上架 2、下架
     */
    @ApiModelProperty(value = "状态：1、上架 2、下架")
    private Integer goodsState;

    @ApiModelProperty(value = "限制级抗生素")
    private Boolean isRestrictedGradeAntibiotics;


    @TableField(exist = false)
    private List<String> files;

    @TableField(exist = false)
    private Integer merchantId;

    public CodexYf() {}

    private static final String IS_TRUE = "是";

    public CodexYf(CodexYfExcel excel) {
        this.code = excel.getCode();
        this.chineseName = excel.getChineseName();
        this.medicalPotionType = excel.getMedicalPotionType();
        this.packingUnit = excel.getPackingUnit();
        this.consumptionUnit = excel.getConsumptionUnit();
        this.needColdStorage = IS_TRUE.equals(excel.getNeedColdStorage());
        this.needRefrigeratedStorage = IS_TRUE.equals(excel.getNeedRefrigeratedStorage());
        this.isPrescription = IS_TRUE.equals(excel.getIsPrescription());
        this.isRestrictedGradeAntibiotics = IS_TRUE.equals(excel.getIsRestrictedGradeAntibiotics());
        super.setCustomNo(excel.getCustomNo());
    }
}
