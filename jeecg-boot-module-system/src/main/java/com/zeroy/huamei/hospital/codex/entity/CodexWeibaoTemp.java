package com.zeroy.huamei.hospital.codex.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeroy.huamei.hospital.rpc.webao.dto.resp.WeiBaoDetailRespDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.resp.WeiBaoSearchRespDTO;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Description: 微保药品信息表
 * @Author: lty
 * @Date: 2024-02-04
 */
@Data
@TableName("zeroy_codex_weibao_temp")
@ApiModel(value = "zeroy_codex_weibao_tmp对象", description = "微保药品临时信息表")
public class CodexWeibaoTemp implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    // 微保ID
    private Long weibaoId;

    // 产品编码
    private String productCode;

    // 名称
    private String name;

    // 通用名
    private String commonName;

    // 品牌名
    private String brandName;

    // 批准文号
    private String approveNumber;

    // otc标识 0 单轨处方 1 OTC甲类 2 OTC乙类 3 双轨处方 99 其他
    private Integer otcMark;

    // 是否需要处方：1需要；其它不需要
    private Integer otcCanBuyFlag;

    // 头图
    private String listIcon;

    // 国标码
    private String countryCode;

    // 规格
    private String specs;

    // 厂家
    private String factory;

    // 商品价格
    private BigDecimal showPrice;

    // 商户ID
    private Long merchantId;

    // 商户名
    private String merchantName;

    //
    private String merchantIcon;

    // 库存
    private BigDecimal stock;

    // 分类名称
    private String categoryName;

    // kv数组可自行做成表格
    private String description;

    // 详情图
    private String images;

    // 门店ID
    private Long shopId;

    private Date createTime;

    private Date updateTime;

    // 图片
    @TableField(exist = false)
    private List<String> pictures;

    @TableField(exist = false)
    private Integer medicinalType;

    public CodexWeibaoTemp(){}

    public CodexWeibaoTemp(WeiBaoSearchRespDTO dto){
        this.weibaoId = dto.getId();
        this.productCode = dto.getProductCode();
        this.name = dto.getName();
        this.commonName = dto.getCommonName();
        this.brandName = dto.getBrandName();
        this.approveNumber = dto.getApproveNumber();
        this.otcMark = dto.getOtcMark();
        this.otcCanBuyFlag = dto.getOtcCanBuyFlag();
        this.listIcon = dto.getListIcon();
        this.countryCode = dto.getCountryCode();
        this.specs = dto.getSpecs();
        this.factory = dto.getFactory();
        this.showPrice = dto.getShowPrice();
        this.merchantId = dto.getMerchantId();
        this.stock = dto.getStock();
    }

    public void fill(WeiBaoDetailRespDTO dto) {
        this.weibaoId = dto.getId();
        this.productCode = dto.getProductCode();
        this.name = dto.getName();
        this.commonName = dto.getCommonName();
        this.approveNumber = dto.getApproveNumber();
        this.listIcon = dto.getListIcon();
        this.countryCode = dto.getCountryCode();
        this.specs = dto.getSpecs();
        this.factory = dto.getFactory();
        this.showPrice = dto.getShowPrice();
        this.merchantId = dto.getMerchantId();
        this.merchantName = dto.getMerchantName();
        this.merchantIcon = dto.getMerchantIcon();
        this.stock = dto.getStock();
        this.categoryName = dto.getCategoryName();
        this.description = dto.getDescription();
        if (dto.getImages() != null) {
            this.images = String.join(",", dto.getImages());
        }
        this.shopId = dto.getShopId();
        this.updateTime = new Date();
    }
}
