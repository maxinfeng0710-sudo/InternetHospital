package com.zeroy.huamei.hospital.rpc.dingdang.dto.resp;


import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 查询店铺商品信息接口-分页响应结果
 * 对应接口返回的 data 字段内容
 */
@Data
public class ShopProductListQueryResponse implements Serializable {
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
         * skuId（必填）
         */
        private Long skuId;

        /**
         * 商品名称（必填）
         */
        private String name;

        /**
         * 状态 0=上架 1=下架（必填）
         */
        private Integer status;

        /**
         * 品牌名（必填）
         */
        private String brandName;

        /**
         * 批准文号（必填）
         */
        private String approveNumber;

        /**
         * 规格（必填）
         */
        private String spec;

        /**
         * 条形码（非必填）
         */
        private String upc;

        /**
         * 小图列表，多个URL英文逗号分隔（必填）
         */
        private String smallImgUrls;

        /**
         * 大图列表，多个URL英文逗号分隔（必填）
         */
        private List<String> bigImgUrls;

        /**
         * 价格，单位：分（必填）
         */
        private String price;

        /**
         * 库存数量（必填）
         */
        private String quantity;

        /**
         * otc标识 0=单轨处方 1=OTC甲类 2=OTC乙类 3=双轨处方 99=其他（必填）
         */
        private Integer otcMark;

        /**
         * 通用名称（必填）
         */
        private String commonName;

        /**
         * 用法用量（必填）
         */
        private String useMethod;

        /**
         * 购买标识：值为2不可直接购买，需处方；其他值可直接购买（非必填）
         */
        private Integer otcCanBuyFlag;

        /**
         * 生产厂家（必填，长度最大100）
         */
        private String manufacturers;

        /**
         * 本位码（非必填，长度最大100）
         */
        private String standardCode;
    }


}
