package com.zeroy.huamei.hospital.codex.excel;

import cn.hutool.core.util.StrUtil;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.math.BigDecimal;

/**
 * @Description: 微保聚合药品线下excel导入辅助类
 * @Author: lty
 * @Date: 2024-11-04
 */
@Data
@ApiModel(value = "微保聚合药品线下excel导入辅助类", description = "微保聚合药品线下excel导入辅助类")
public class CodexWeibaoAggregateExcel {
    @Excel(name = "药品编码")
    private String code;
    @Excel(name = "商品分类")
    private String customNo;
    @Excel(name = "商品名")
    private String chineseName;
    @Excel(name = "通用名")
    private String generalName;
    @Excel(name = "剂型")
    private String medicalPotionType;
    @Excel(name = "规格")
    private String spec;
    @Excel(name = "拆零单位")
    private String consumptionUnit;
    @Excel(name = "整包装单位")
    private String packingUnit;
    @Excel(name = "是否阴凉")
    private String needColdStorage;
    @Excel(name = "是否冷藏")
    private String needRefrigeratedStorage;
    @Excel(name = "凭处方")
    private String isPrescription;
    @Excel(name = "是否中药饮片")
    private String isChineseMedicine;
    @Excel(name = "生产厂家")
    private String productArea;
    @Excel(name = "批准文号")
    private String approvalNumber;
    @Excel(name = "库存")
    private BigDecimal stock;
    @Excel(name = "销售价")
    private BigDecimal price;
    @Excel(name = "限制级抗生素")
    private String isRestrictedGradeAntibiotics;

    public boolean existAllInfo() {
        return StrUtil.isNotBlank(this.code)
                && StrUtil.isNotBlank(this.customNo)
                && StrUtil.isNotBlank(this.chineseName)
                && StrUtil.isNotBlank(this.generalName)
                && StrUtil.isNotBlank(this.medicalPotionType)
                && this.stock != null
                && StrUtil.isNotBlank(this.spec)
                && StrUtil.isNotBlank(this.packingUnit)
                && StrUtil.isNotBlank(this.needColdStorage)
                && StrUtil.isNotBlank(this.needRefrigeratedStorage)
                && StrUtil.isNotBlank(this.isPrescription)
                && StrUtil.isNotBlank(this.productArea)
                && price != null;
    }
}
