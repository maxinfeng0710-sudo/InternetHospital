package com.zeroy.huamei.hospital.rpc.dingdang.dto.resp;


import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 查询店铺商品信息接口-分页响应结果
 * 对应接口返回的 data 字段内容
 */
@Data
public class ShopBaseProductListQueryResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 页数（必填）
     */
    private Integer pageNo;

    /**
     * 每页条数（必填）
     */
    private Integer pageSize;

    /**
     * 总条数（必填）
     */
    private Integer total;

    /**
     * 总页数（必填）
     */
    private Integer pages;

    /**
     * 商品明细列表（必填）
     */
    private List<ProductInfo> rows;


    /**
     * 商品明细实体
     * 对应 rows 列表的单个元素
     */
    @Data
    public static class ProductInfo implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * skuId
         */
        private Long skuId;

        /**
         * 通用名
         */
        private String commonName;

        /**
         * 品牌
         */
        private String brandName;

        /**
         * 用法用量
         */
        private String useMethod;

        /**
         * 功能主治
         */
        private String mainFunction;

        /**
         * 不良反应
         */
        private String adverseReaction;

        /**
         * 注意事项
         */
        private String attentionMatters;

        /**
         * otc标识 0 单轨处方 1 OTC甲类 2 OTC乙类 3 双轨处方 99 其他
         * 0或者3药品下单时候必须有处方单
         */
        private Integer otcMark;

        /**
         * 生产厂商
         */
        private String manufacturers;

        /**
         * 单位
         */
        private String drugUnit;

        /**
         * 单位名称
         */
        private String drugUnitName;

        /**
         * 名称
         */
        private String frontName;

        /**
         * 第三级分类名称
         */
        private String b2cDirectoryName;

        /**
         * 条形码
         */
        private String barcode;

        /**
         * 规格
         */
        private String packageSpecifications;

        /**
         * 国药准字
         */
        private String approvalNumber;

        /**
         * 图片列表
         */
        private List<String> midImgUrls;

        /**
         * 剂型
         */
        private String dosageFormsName;

        /**
         * 禁忌
         */
        private String useTabu;

        /**
         * 许可持有人
         */
        private String permitHolderName;

        /**
         * 许可持有人地址
         */
        private String permitHolderAddress;

        /**
         * 生产地址
         */
        private String productionAddress;

        /**
         * 本位码
         */
        private String standardCode;

        /**
         * sku状态 1为上架0为下架
         */
        private Integer skuStatus;

        /**
         * 三级分类，用\分隔
         */
        private String b2cOrgCodeName;

        private List<ShopProductListQueryResponse.ProductInfo> shopProductListQueryResponses;
    }


}
