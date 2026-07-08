package com.zeroy.huamei.hospital.codex.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.api.dingdang.dto.DingDangPharmaceuticalsDTO;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto.JingDongPharmaceuticalsDTO;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto.YaoFangWangPharmaceuticalsDTO;
import com.zeroy.huamei.hospital.codex.excel.*;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopBaseProductListQueryResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopProductListQueryResponse;
import com.zeroy.huamei.hospital.rpc.jiuzt.entity.JiuztPrescriptionSku;
import com.zeroy.huamei.hospital.rpc.webao.dto.resp.WeiBaoDetailRespDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.UUID;

/**
 * @Description: 药品基本信息表
 * @Author: lty
 * @Date: 2022-09-13
 */
@Data
@TableName("zeroy_codex_base")
@ApiModel(value = "zeroy_codex_base对象", description = "药品基础信息表")
public class CodexBase implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @Excel(name = "ID", width = 15)
    @TableId(type = IdType.INPUT)
    @ApiModelProperty(value = "ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /**
     * 商品通用名
     */
    @Excel(name = "商品通用名", width = 20)
    @ApiModelProperty(value = "商品通用名")
    private String generalName;
    /**
     * 监管平台药品分类Code
     */
    @Excel(name = "监管平台药品分类Code", width = 25)
    private String customNo;
    /**
     * 生产厂家
     */
    @Excel(name = "生产厂家", width = 35)
    @ApiModelProperty(value = "生产厂家")
    private String productArea;
    /**
     * 批准文号
     */
    @Excel(name = "批准文号", width = 30)
    @ApiModelProperty(value = "批准文号")
    private String approvalNumber;
    /**
     * 规格
     */
    @Excel(name = "规格", width = 20)
    @ApiModelProperty(value = "规格")
    private String spec;
    /**
     * 来源：11-九州通；99-其它
     */
    @Excel(name = "来源", width = 15, dicCode = "codex_source")
    @ApiModelProperty(value = "来源：11-九州通；99-其它")
    private Integer source;
    /**
     * 创建时间
     */
    @Excel(name = "创建时间", width = 25, exportFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
    /**
     * 修改时间
     */
    @Excel(name = "修改时间", width = 25, exportFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "修改时间")
    private Date updateTime;

    @ApiModelProperty(value = "分类：1-中药；2-西药")
    private Integer medicinalType;

    @ApiModelProperty(value = "是否在架")
    private Boolean isEnabled;

    @ApiModelProperty(value = "单价")
    private BigDecimal price;

    @ApiModelProperty(value = "库存")
    private BigDecimal stock;

    @ApiModelProperty(value = "是否卫健委备案")
    private Boolean isUpload;

    // 药房目录id
    private Integer menuId;

    @TableField(exist = false)
    private String eachDose;

    public CodexBase(){}

    public CodexBase(Long id, boolean isUpload){
        this.id = id;
        this.isUpload = isUpload;
    }

    public CodexBase(CodexQianbs qianbs){
        this.id = qianbs.getBaseId();
        this.generalName = qianbs.getGeneralName();
        this.customNo = qianbs.getCustomNo();
        this.spec = qianbs.getSpec();
        this.medicinalType = qianbs.getMedicinalType();
        this.productArea = qianbs.getProductArea();
        this.approvalNumber = qianbs.getApprovalNumber();
        this.stock = qianbs.getStock();
        this.price = qianbs.getPrice();
        this.isEnabled = true;
        this.isUpload = false;
        this.source = SOURCE_QIANBS;
    }

    public CodexBase(CodexShuWeiKang shuWeiKang){
        this.id = shuWeiKang.getBaseId();
        this.generalName = shuWeiKang.getGeneralName();
        this.customNo = shuWeiKang.getCustomNo();
        this.spec = shuWeiKang.getSpec();
        this.medicinalType = shuWeiKang.getMedicinalType();
        this.productArea = shuWeiKang.getProductArea();
        this.approvalNumber = shuWeiKang.getApprovalNumber();
        this.stock = shuWeiKang.getStock();
        this.price = shuWeiKang.getPrice();
        this.isEnabled = true;
        this.isUpload = false;
        this.source = SOURCE_SHUWEIKANG;
    }

    public CodexBase(CodexQiChengXing qiChengXing){
        this.id = qiChengXing.getBaseId();
        this.generalName = qiChengXing.getGeneralName();
        this.customNo = qiChengXing.getCustomNo();
        this.spec = qiChengXing.getSpec();
        this.medicinalType = qiChengXing.getMedicinalType();
        this.productArea = qiChengXing.getProductArea();
        this.approvalNumber = qiChengXing.getApprovalNumber();
        this.stock = qiChengXing.getStock();
        this.price = qiChengXing.getPrice();
        this.isEnabled = true;
        this.isUpload = false;
        this.source = SOURCE_QICHENGXING;
    }

    public CodexBase(CodexYuanLi yuanli){
        this.id = yuanli.getBaseId();
        this.generalName = yuanli.getGeneralName();
        this.customNo = yuanli.getCustomNo();
        this.spec = yuanli.getSpec();
        this.medicinalType = yuanli.getMedicinalType();
        this.productArea = yuanli.getProductArea();
        this.approvalNumber = yuanli.getApprovalNumber();
        this.stock = yuanli.getStock();
        this.price = yuanli.getPrice();
        this.isEnabled = true;
        this.isUpload = false;
        this.source = SOURCE_YUANLI;
    }

    public CodexBase(CodexFusx fusx){
        this.id = fusx.getBaseId();
        this.generalName = fusx.getGeneralName();
        this.customNo = fusx.getCustomNo();
        this.spec = fusx.getSpec();
        this.medicinalType = fusx.getMedicinalType();
        this.productArea = fusx.getProductArea();
        this.approvalNumber = fusx.getApprovalNumber();
        this.stock = fusx.getStock();
        this.price = fusx.getPrice();
        this.isEnabled = true;
        this.isUpload = false;
        this.source = SOURCE_FUSX;
    }

    public CodexBase(CodexRenz renz){
        this.id = renz.getBaseId();
        this.generalName = renz.getGeneralName();
        this.customNo = renz.getCustomNo();
        this.spec = renz.getSpec();
        this.medicinalType = renz.getMedicinalType();
        this.productArea = renz.getProductArea();
        this.approvalNumber = renz.getApprovalNumber();
        this.stock = renz.getStock();
        this.price = renz.getPrice();
        this.isEnabled = true;
        this.isUpload = false;
        this.source = SOURCE_RENZ;
    }

    public CodexBase(CodexWeibaoAggregate codexWeibaoAggregate){
        this.id = codexWeibaoAggregate.getBaseId();
        this.generalName = codexWeibaoAggregate.getGeneralName();
        this.customNo = codexWeibaoAggregate.getCustomNo();
        this.spec = codexWeibaoAggregate.getSpec();
        this.medicinalType = codexWeibaoAggregate.getMedicinalType();
        this.productArea = codexWeibaoAggregate.getProductArea();
        this.approvalNumber = codexWeibaoAggregate.getApprovalNumber();
        this.stock = codexWeibaoAggregate.getStock();
        this.price = codexWeibaoAggregate.getPrice();
        this.isEnabled = true;
        this.isUpload = false;
        this.source = SOURCE_WEIBAO_AGGREGATE;
    }

    public CodexBase(CodexYf yf){
        this.id = yf.getBaseId();
        this.generalName = yf.getGeneralName();
        this.customNo = yf.getCustomNo();
        this.spec = yf.getSpec();
        this.medicinalType = yf.getMedicinalType();
        this.productArea = yf.getProductArea();
        this.approvalNumber = yf.getApprovalNumber();
        this.stock = yf.getStock();
        this.price = yf.getPrice();
        this.isEnabled = true;
        this.isUpload = false;
        this.source = SOURCE_HFQC;
    }

    public CodexBase(CodexHfqc hfqc){
        this.id = hfqc.getBaseId();
        this.generalName = hfqc.getGeneralName();
        this.customNo = hfqc.getCustomNo();
        this.spec = hfqc.getSpec();
        this.medicinalType = hfqc.getMedicinalType();
        this.productArea = hfqc.getProductArea();
        this.approvalNumber = hfqc.getApprovalNumber();
        this.stock = hfqc.getStock();
        this.price = hfqc.getPrice();
        this.isEnabled = true;
        this.isUpload = false;
        this.source = SOURCE_HFQC;
    }

    public CodexBase(CodexMuk muk){
        this.id = muk.getBaseId();
        this.generalName = muk.getGeneralName();
        this.customNo = muk.getCustomNo();
        this.spec = muk.getSpec();
        this.medicinalType = muk.getMedicinalType();
        this.productArea = muk.getProductArea();
        this.approvalNumber = muk.getApprovalNumber();
        this.stock = muk.getStock();
        this.price = muk.getPrice();
        this.isEnabled = true;
        this.isUpload = false;
        this.source = SOURCE_MUK;
    }

    public CodexBase(CodexWeibao weibao){
        this.id = weibao.getBaseId();
        if (this.id == null) {
            this.id = UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE;
            weibao.setBaseId(this.id);
        }
        this.generalName = weibao.getGeneralName();
        this.customNo = weibao.getCustomNo();
        this.spec = weibao.getSpec();
        this.medicinalType = weibao.getMedicinalType();
        this.productArea = weibao.getProductArea();
        this.approvalNumber = weibao.getApprovalNumber();
        this.stock = weibao.getStock();
        this.price = weibao.getPrice();
        this.isEnabled = true;
        this.isUpload = false;
        this.source = SOURCE_WEIBAO;
    }

    public CodexBase(WeiBaoDetailRespDTO weibao){
        //TODO detail对象属性未确定
        this.id = UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE;
        //this.generalName = weibao.getGeneralName();
        //this.customNo = weibao.getCustomNo();
        //this.spec = weibao.getSpec();
        //this.medicinalType = weibao.getMedicinalType();
        //this.productArea = weibao.getProductArea();
        //this.approvalNumber = weibao.getApprovalNumber();
        this.stock = weibao.getStock();
        this.price = weibao.getShowPrice();
        this.isEnabled = true;
        this.isUpload = false;
        this.source = SOURCE_WEIBAO;
    }

    public CodexBase(CodexJiuztExcel excel){
        this.id = UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE;
        this.generalName = excel.getGeneralName();
        this.productArea = excel.getProductArea();
        this.approvalNumber = excel.getApprovalNumber();
        this.spec = excel.getSpec();
        this.medicinalType = 2;
        this.isEnabled = true;
        this.source = SOURCE_JIUZT;
        this.createTime = new Date();
        this.isUpload = false;
    }

    private static final String IS_TRUE = "是";
    private static final String CHINESE_MEDICINE = "中药饮片";

    public CodexBase(CodexQianbsExcel excel){
        this.id = UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE;
        this.generalName = excel.getGeneralName();
        this.spec = excel.getSpec();
        this.medicinalType = IS_TRUE.equals(excel.getIsChineseMedicine()) ? 1 : 2;
        this.productArea = excel.getProductArea();
        this.approvalNumber = excel.getApprovalNumber();
        this.stock = excel.getStock();
        this.price = excel.getPrice();
        this.customNo = excel.getCustomNo();
        this.isEnabled = true;
        this.source = SOURCE_QIANBS;
        this.createTime = new Date();
        this.isUpload = false;
    }

    public CodexBase(CodexYuanLiExcel excel){
        this.id = UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE;
        this.generalName = excel.getGeneralName();
        this.spec = excel.getSpec();
        this.medicinalType = IS_TRUE.equals(excel.getIsChineseMedicine()) ? 1 : 2;
        this.productArea = excel.getProductArea();
        this.approvalNumber = excel.getApprovalNumber();
        this.stock = excel.getStock();
        this.price = excel.getPrice();
        this.customNo = excel.getCustomNo();
        this.isEnabled = true;
        this.source = SOURCE_YUANLI;
        this.createTime = new Date();
        this.isUpload = false;
    }
    public CodexBase(CodexQiChengXingExcel excel){
        this.id = UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE;
        this.generalName = excel.getGeneralName();
        this.spec = excel.getSpec();
        this.medicinalType = IS_TRUE.equals(excel.getIsChineseMedicine()) ? 1 : 2;
        this.productArea = excel.getProductArea();
        this.approvalNumber = excel.getApprovalNumber();
        this.stock = excel.getStock();
        this.price = excel.getPrice();
        this.customNo = excel.getCustomNo();
        this.isEnabled = true;
        this.source = SOURCE_QICHENGXING;
        this.createTime = new Date();
        this.isUpload = false;
    }

    public CodexBase(CodexShuWeiKangExcel excel){
        this.id = UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE;
        this.generalName = excel.getGeneralName();
        this.spec = excel.getSpec();
        this.medicinalType = IS_TRUE.equals(excel.getIsChineseMedicine()) ? 1 : 2;
        this.productArea = excel.getProductArea();
        this.approvalNumber = excel.getApprovalNumber();
        this.stock = excel.getStock();
        this.price = excel.getPrice();
        this.customNo = excel.getCustomNo();
        this.isEnabled = true;
        this.source = SOURCE_SHUWEIKANG;
        this.createTime = new Date();
        this.isUpload = false;
    }

    public CodexBase(JingDongPharmaceuticalsDTO jd){
        this.id = UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE;
        this.generalName = jd.getGeneralName();
        this.spec = jd.getSpec();
        this.medicinalType = IS_TRUE.equals(jd.getIsChineseMedicine()) ? 1 : 2;
        this.productArea = jd.getProductArea();
        this.approvalNumber = jd.getApprovalNumber();
        this.stock = jd.getStock();
        this.price = jd.getPrice();
        this.customNo = jd.getCustomNo();
        this.isEnabled = true;
        this.source = SOURCE_JINGDONG;
        this.createTime = new Date();
        this.isUpload = false;
    }

    public CodexBase(YaoFangWangPharmaceuticalsDTO jd){
        this.id = UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE;
        this.generalName = jd.getGeneralName();
        this.spec = jd.getSpec();
        this.medicinalType = IS_TRUE.equals(jd.getIsChineseMedicine()) ? 1 : 2;
        this.productArea = jd.getProductArea();
        this.approvalNumber = jd.getApprovalNumber();
        this.stock = jd.getStock();
        this.price = jd.getPrice();
        this.customNo = jd.getCustomNo();
        this.isEnabled = true;
        this.source = SOURCE_YAOFANGWANG;
        this.createTime = new Date();
        this.isUpload = false;
    }

    public CodexBase(CodexFusxExcel excel){
        this.id = UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE;
        this.generalName = excel.getGeneralName();
        this.spec = excel.getSpec();
        this.medicinalType = IS_TRUE.equals(excel.getIsChineseMedicine()) ? 1 : 2;
        this.productArea = excel.getProductArea();
        this.approvalNumber = excel.getApprovalNumber();
        this.stock = excel.getStock();
        this.price = excel.getPrice();
        this.customNo = excel.getCustomNo();
        this.isEnabled = true;
        this.source = SOURCE_FUSX;
        this.createTime = new Date();
        this.isUpload = false;
    }

    public CodexBase(CodexRenzExcel excel){
        this.id = UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE;
        this.generalName = excel.getGeneralName();
        this.spec = excel.getSpec();
        this.medicinalType = IS_TRUE.equals(excel.getIsChineseMedicine()) ? 1 : 2;
        this.productArea = excel.getProductArea();
        this.approvalNumber = excel.getApprovalNumber();
        this.stock = excel.getStock();
        this.price = excel.getPrice();
        this.customNo = excel.getCustomNo();
        this.isEnabled = true;
        this.source = SOURCE_RENZ;
        this.createTime = new Date();
        this.isUpload = false;
    }

    public CodexBase(CodexWeibaoAggregateExcel excel){
        this.id = UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE;
        this.generalName = excel.getGeneralName();
        this.spec = excel.getSpec();
        this.medicinalType = IS_TRUE.equals(excel.getIsChineseMedicine()) ? 1 : 2;
        this.productArea = excel.getProductArea();
        this.approvalNumber = excel.getApprovalNumber();
        this.stock = excel.getStock();
        this.price = excel.getPrice();
        this.customNo = excel.getCustomNo();
        this.isEnabled = true;
        this.source = SOURCE_WEIBAO_AGGREGATE;
        this.createTime = new Date();
        this.isUpload = false;
    }

    public CodexBase(CodexMukExcel excel){
        this.id = UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE;
        this.generalName = excel.getGeneralName();
        this.spec = excel.getSpec();
        this.medicinalType = IS_TRUE.equals(excel.getIsChineseMedicine()) ? 1 : 2;
        this.productArea = excel.getProductArea();
        this.approvalNumber = excel.getApprovalNumber();
        this.stock = excel.getStock();
        this.price = excel.getPrice();
        this.customNo = excel.getCustomNo();
        this.isEnabled = true;
        this.source = SOURCE_MUK;
        this.createTime = new Date();
        this.isUpload = false;
    }


    public CodexBase(CodexHfqcExcel excel){
        this.id = UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE;
        this.generalName = excel.getGeneralName();
        this.spec = excel.getSpec();
        this.medicinalType = IS_TRUE.equals(excel.getIsChineseMedicine()) ? 1 : 2;
        this.productArea = excel.getProductArea();
        this.approvalNumber = excel.getApprovalNumber();
        this.stock = excel.getStock();
        this.price = excel.getPrice();
        this.customNo = excel.getCustomNo();
        this.isEnabled = true;
        this.source = SOURCE_HFQC;
        this.createTime = new Date();
        this.isUpload = false;
    }

    public CodexBase(CodexYfExcel excel){
        this.id = UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE;
        this.generalName = excel.getGeneralName();
        this.spec = excel.getSpec();
        this.medicinalType = IS_TRUE.equals(excel.getIsChineseMedicine()) ? 1 : 2;
        this.productArea = excel.getProductArea();
        this.approvalNumber = excel.getApprovalNumber();
        this.stock = excel.getStock();
        this.price = excel.getPrice();
        this.customNo = excel.getCustomNo();
        this.isEnabled = true;
        this.source = SOURCE_YF;
        this.createTime = new Date();
        this.isUpload = false;
    }

    public CodexBase(ShopBaseProductListQueryResponse.ProductInfo dd, ShopProductListQueryResponse.ProductInfo matchProduct){
        matchProduct.setPrice(new BigDecimal(matchProduct.getPrice())
                .divide(new BigDecimal(100), 2, RoundingMode.HALF_UP).toString());

        this.id = UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE;
        this.generalName = dd.getCommonName();
        this.spec = dd.getPackageSpecifications();
        String b2cDirectoryName = dd.getB2cOrgCodeName();
        String firstLevelDir = null;
        if (b2cDirectoryName != null && !b2cDirectoryName.trim().isEmpty()) {
            String[] dirs = b2cDirectoryName.split("\\\\");
            // 确保数组有值，再取第一级
            if (dirs.length > 0) {
                firstLevelDir = dirs[0].trim(); // 去空格更安全
            }
        }
        if (firstLevelDir != null) {
            if ("中西药品".equals(firstLevelDir)) {
                this.medicinalType = 2;
            }
            else if ("医疗器械".equals(firstLevelDir)) {
                this.medicinalType = 3;
            }
            else if ("中药饮片".equals(firstLevelDir)) {
                this.medicinalType = 1;
            }
            else if ("个人护理".equals(firstLevelDir)) {
                this.medicinalType = 8;
            }
            else if ("营养保健".equals(firstLevelDir)) {
                this.medicinalType = 9;
            }
            else if ("成人用品".equals(firstLevelDir)) {
                this.medicinalType = 10;
            }
            else if ("宠物商品".equals(firstLevelDir)) {
                this.medicinalType = 11;
            }
            else {
                this.medicinalType = 7;
            }
        }
        this.productArea = dd.getManufacturers();
        this.approvalNumber = dd.getApprovalNumber();
        this.stock = new BigDecimal(matchProduct.getQuantity());
        this.price = new BigDecimal(matchProduct.getPrice());
        this.customNo = dd.getB2cDirectoryName();
        this.isEnabled = true;
        this.source = SOURCE_DINGDANG;
        this.createTime = new Date();
        this.isUpload = false;
    }

    public static int SOURCE_JIUZT = 11;
    public static int SOURCE_QIANBS = 12;
    public static int SOURCE_FUSX = 13;
    public static int SOURCE_RENZ = 14;
    public static int SOURCE_MUK = 15;
    public static int SOURCE_WEIBAO = 16;
    public static int SOURCE_HFQC = 17;
    public static int SOURCE_WEIBAO_AGGREGATE = 18;
    public static int SOURCE_YF = 19;
    public static int SOURCE_JINGDONG = 20;
    public static int SOURCE_YUANLI = 21;
    public static int SOURCE_SHUWEIKANG = 22;
    public static int SOURCE_QICHENGXING = 23;
    public static int SOURCE_YAOFANGWANG = 24;
    public static int SOURCE_DINGDANG = 25;

    public void updateInfo(JiuztPrescriptionSku sku) {
        this.price = sku.getPrice();
        this.stock = sku.getStock();
    }
}
