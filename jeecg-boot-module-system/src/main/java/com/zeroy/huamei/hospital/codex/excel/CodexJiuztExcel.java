package com.zeroy.huamei.hospital.codex.excel;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

/**
 * @Description: 九州通药品线下excel导入辅助类
 * @Author: lty
 * @Date: 2022-09-14
 */
@Data
@ApiModel(value = "九州通药品线下excel导入辅助类", description = "九州通药品线下excel导入辅助类")
public class CodexJiuztExcel {
    @Excel(name = "SPU编码")
    private String code;
    @Excel(name = "商品名称")
    private String chineseName;
    @Excel(name = "商品形式")
    private String commodityForm;
    @Excel(name = "一级分类")
    private String firstClassification;
    @Excel(name = "二级分类")
    private String secondClassification;
    @Excel(name = "三级分类")
    private String thirdClassification;
    @Excel(name = "商品品牌")
    private String brandName;
    @Excel(name = "医药通用名")
    private String generalName;
    @Excel(name = "医药药品类型", dicCode = "codex_medical_type")
    private Integer medicalType;
    @Excel(name = "医药处方药属性", dicCode = "codex_medical_otc_type")
    private Integer medicalOtcType;
    @Excel(name = "医药生产厂家")
    private String productArea;
    @Excel(name = "医药批准文号")
    private String approvalNumber;
    @Excel(name = "医药规格")
    private String spec;
}
