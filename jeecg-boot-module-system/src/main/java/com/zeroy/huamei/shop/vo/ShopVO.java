package com.zeroy.huamei.shop.vo;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.codex.entity.*;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopBaseProductListQueryResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopProductListQueryResponse;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Data
public class ShopVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long shopId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long merchantId;

    private String id;

    // 通用名称
    private String generalName;

    // 商品名称
    private String chineseName;

    // 规格
    private String spec;

    // 是否处方药
    private Boolean isPrescription;

    // 价格
    private BigDecimal price;

    //类型 1 2 3
    private Integer medicinalType;

    public String getPriceStr() {
        if (this.price == null) {
            return "";
        }
        return this.price.stripTrailingZeros().toPlainString();
    }

    // 价格
    private BigDecimal originalPrice;

    public String getOriginalPriceStr() {
        if (this.originalPrice == null) {
            return "";
        }
        return this.originalPrice.stripTrailingZeros().toPlainString();
    }

    // 库存
    private BigDecimal stock;

    // 图片
    private List<String> pictures;

    // 分类
    private String type;

    // 批准文号
    private String approvalNumber;

    // 厂商
    private String product;

    public ShopVO(){}

    public ShopVO(CodexQianbs codex){
        this.id = codex.getBaseId().toString();
        this.generalName = codex.getGeneralName();
        this.chineseName = codex.getChineseName();
        this.spec = codex.getSpec();
        this.isPrescription = codex.getIsPrescription();
        this.price = codex.getPrice();
        this.stock = codex.getStock();
        this.pictures = codex.getFiles();
        this.type = codex.getCustomNo();
        this.approvalNumber = codex.getApprovalNumber();
        this.product = codex.getProductArea();
        this.medicinalType = codex.getMedicinalType();
    }

    public ShopVO(CodexYaoFangWang codex){
        this.id = codex.getBaseId().toString();
        this.generalName = codex.getGeneralName();
        this.chineseName = codex.getChineseName();
        this.spec = codex.getSpec();
        this.isPrescription = codex.getIsPrescription();
        this.price = codex.getPrice();
        this.stock = codex.getStock();
        this.pictures = codex.getFiles();
        this.type = codex.getCustomNo();
        this.approvalNumber = codex.getApprovalNumber();
        this.product = codex.getProductArea();
        this.medicinalType = codex.getMedicinalType();
    }

    public ShopVO(CodexWeibaoAggregate codex){
        this.id = codex.getBaseId().toString();
        this.generalName = codex.getGeneralName();
        this.chineseName = codex.getChineseName();
        this.spec = codex.getSpec();
        this.isPrescription = codex.getIsPrescription();
        this.price = codex.getPrice();
        this.stock = codex.getStock();
        this.pictures = codex.getFiles();
        this.type = codex.getCustomNo();
        this.approvalNumber = codex.getApprovalNumber();
        this.product = codex.getProductArea();
        this.medicinalType = codex.getMedicinalType();
    }

    public ShopVO(CodexWeibaoTemp temp) {
        this.id = temp.getId().toString();
        this.generalName = temp.getCommonName();
        this.chineseName = temp.getName();
        this.spec = temp.getSpecs();
        this.isPrescription = temp.getOtcMark() == 0 || temp.getOtcMark() == 3;
        this.price = temp.getShowPrice();
        this.stock = temp.getStock();
        if (StrUtil.isNotBlank(temp.getImages())) {
            this.pictures = Arrays.asList(temp.getImages().split(","));
        }
        if (temp.getPictures() != null && temp.getPictures().size() > 0) {
            this.pictures = temp.getPictures();
        }
        this.type = temp.getCategoryName();
        this.approvalNumber = temp.getApproveNumber();
        this.product = temp.getFactory();
        this.medicinalType = temp.getMedicinalType();
    }

    public ShopVO(CodexYf codexYf) {
        this.id = codexYf.getBaseId().toString();
        this.generalName = codexYf.getGeneralName();
        this.chineseName = codexYf.getChineseName();
        this.spec = codexYf.getSpec();
        this.isPrescription = codexYf.getIsPrescription();
        this.price = codexYf.getPrice();
        this.stock = codexYf.getStock();
        this.pictures = codexYf.getFiles();
        this.type = codexYf.getCustomNo();
        this.approvalNumber = codexYf.getApprovalNumber();
        this.product = codexYf.getProductArea();
        this.medicinalType =  codexYf.getMedicinalType();
    }


    public ShopVO(CodexShuWeiKang codexShuWeiKang) {
        this.id = codexShuWeiKang.getBaseId().toString();
        this.generalName = codexShuWeiKang.getGeneralName();
        this.chineseName = codexShuWeiKang.getChineseName();
        this.spec = codexShuWeiKang.getSpec();
        this.isPrescription = codexShuWeiKang.getIsPrescription();
        this.price = codexShuWeiKang.getPrice();
        this.stock = codexShuWeiKang.getStock();
        this.pictures = codexShuWeiKang.getFiles();
        this.type = codexShuWeiKang.getCustomNo();
        this.approvalNumber = codexShuWeiKang.getApprovalNumber();
        this.product = codexShuWeiKang.getProductArea();
        this.medicinalType =  codexShuWeiKang.getMedicinalType();
    }


    public ShopVO(ShopBaseProductListQueryResponse.ProductInfo productInfo) {
        ShopProductListQueryResponse.ProductInfo matchProduct = getProductBySkuId(productInfo.getShopProductListQueryResponses(), productInfo.getSkuId());
        this.id = productInfo.getSkuId().toString();
        this.generalName = productInfo.getCommonName();
        this.chineseName = productInfo.getFrontName();
        this.spec = productInfo.getPackageSpecifications();
        if(productInfo.getOtcMark()==0 || productInfo.getOtcMark() == 3){
            this.isPrescription = true;
        } else {
            this.isPrescription = false;
        }
        this.price = new BigDecimal(matchProduct.getPrice());
        this.stock = new BigDecimal(matchProduct.getQuantity());
        this.pictures = productInfo.getMidImgUrls();
        this.type = productInfo.getB2cDirectoryName();
        this.approvalNumber = productInfo.getApprovalNumber();
        this.product = productInfo.getManufacturers();
        String b2cDirectoryName = productInfo.getB2cOrgCodeName();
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
    }


    public ShopProductListQueryResponse.ProductInfo getProductBySkuId(
            List<ShopProductListQueryResponse.ProductInfo> productInfos,
            Long skuId
    ) {
        // 空列表直接返回null
        if (productInfos == null || productInfos.isEmpty() || skuId == null) {
            return null;
        }

        // 根据 skuId 匹配第一条数据
        return productInfos.stream()
                .filter(Objects::nonNull) // 过滤null商品
                .filter(p -> skuId.equals(p.getSkuId())) // skuId 精确匹配
                .findFirst() // 取第一条
                .orElse(null); // 找不到返回null
    }

}
