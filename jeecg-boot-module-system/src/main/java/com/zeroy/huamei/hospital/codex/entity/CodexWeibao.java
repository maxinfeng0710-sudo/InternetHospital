package com.zeroy.huamei.hospital.codex.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;
import java.util.Optional;

/**
 * @Description: 微保药品信息表
 * @Author: lty
 * @Date: 2024-01-22
 */
@Data
@TableName(value = "zeroy_codex_weibao",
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
@ApiModel(value = "zeroy_codex_weibao对象", description = "微保药品信息表")
public class CodexWeibao extends CodexBase implements Serializable {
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
     * 微保药品唯一标识
     */
    @Excel(name = "weibaoId", width = 20)
    @ApiModelProperty(value = "weibaoId")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long weibaoId;

    @Excel(name = "商品编码")
    private String productCode;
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
     * 是否处方药
     */
    @ApiModelProperty(value = "是否处方药")
    private Boolean isPrescription;

    @ApiModelProperty(value = "限制级抗生素")
    private Boolean isRestrictedGradeAntibiotics;

    // 商户ID
    private Long merchantId;

    // 商户ID
    private Long shopId;

    // 商户名
    private String merchantName;

    // 头图
    @TableField(exist = false)
    private String listIcon;

    // 详情图
    @TableField(exist = false)
    private String images;

    // 商户图
    @TableField(exist = false)
    private String merchantIcon;

    // 品牌名
    private String brandName;

    // otc标识 0 单轨处方 1 OTC甲类 2 OTC乙类 3 双轨处方 99 其他
    private Integer otcMark;

    // 国标码
    private String countryCode;

    // kv数组可自行做成表格
    private String description;


    public CodexWeibao() {}

    public CodexWeibao(CodexWeibaoTemp temp) {
        super.setCreateTime(temp.getCreateTime());
        super.setGeneralName(StringUtils.isNotBlank(temp.getCommonName()) ? temp.getCommonName() : temp.getName());
        super.setSpec(temp.getSpecs());
        super.setProductArea(temp.getFactory());
        super.setPrice(temp.getShowPrice());
        super.setStock(temp.getStock());
        super.setApprovalNumber(temp.getApproveNumber());
        super.setCustomNo(temp.getCategoryName());
        // 微保只有西药
        super.setMedicinalType(2);
        if(StringUtils.isNotBlank(temp.getApproveNumber())){
            if(temp.getApproveNumber().contains("械")){
                super.setMedicinalType(3);
            }
        }
        super.setSource(CodexWeibao.SOURCE_WEIBAO);

        this.otcMark = temp.getOtcMark();
        Optional<Integer> otcMarkOptional = Optional.ofNullable(temp.getOtcMark());
        this.isPrescription = otcMarkOptional.filter(mark -> mark == 0 || mark == 3).isPresent() ? true : false;
        this.weibaoId = temp.getWeibaoId();
        this.productCode = temp.getProductCode();
        this.chineseName = temp.getName();
        this.countryCode = temp.getCountryCode();
        this.merchantId = temp.getMerchantId();
        this.merchantName = temp.getMerchantName();
        this.description = temp.getDescription();
        this.shopId = temp.getShopId();
        this.listIcon = temp.getListIcon();
        this.images = temp.getImages();
        this.merchantIcon = temp.getMerchantIcon();
        this.brandName = temp.getBrandName();
    }
}
